"""Source differences for Fabric Minecraft GUI extraction and rendering."""
import re

def legacy_drawing(source):
    """Pass the old implicit shader tint and text opacity into each extracted draw."""
    calls = re.compile(r'\.(drawString|drawCenteredString|text|centeredText|blitSprite|blit)\(')
    changes=[]
    for match in calls.finditer(source):
        method=match[1]
        spans=[]
        start=match.end()
        depth=0
        quoted=False
        escaped=False
        for i in range(start,len(source)):
            ch=source[i]
            if quoted:
                if escaped: escaped=False
                elif ch==chr(92): escaped=True
                elif ch=='"': quoted=False
            elif ch=='"': quoted=True
            elif ch in '([{': depth+=1
            elif ch==')' and depth==0:
                spans.append((start,i))
                break
            elif ch in ')]}': depth-=1
            elif ch==',' and depth==0:
                spans.append((start,i));start=i+1
        if method in ('blitSprite','blit'):
            counts = (6,10) if method=='blitSprite' else (10,12)
            if len(spans) in counts and 'RenderPipelines.GUI_TEXTURED' in source[slice(*spans[0])]:
                end=spans[-1][1];changes.append((end,end,', GuiCanvas.tint'))
        elif len(spans) in (5,6):
            a,b=spans[4]
            value=source[a:b].strip()
            changes.append((a,b,' GuiCanvas.textColor('+value+')'))
    for a,b,value in reversed(changes):
        source=source[:a]+value+source[b:]
    return source

def transform(path, s, version):
    if '/friend/client/' not in path or '/mixin/' in path and not path.endswith('GraphicsStateAccess.java'):
        return s
    short = path.rsplit('/',1)[-1]
    newer = version != '1.21.11'
    if short == 'CompanionRenderState.java' and version in ('26.2','26.3'):
        s=s.replace('offhand.is(ItemTags.FLOWERS)','(offhand.is(ItemTags.SMALL_FLOWERS) || offhand.is(ItemTags.TALL_FLOWERS))' if version=='26.2' else 'offhand.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.withDefaultNamespace("flowers")))')
    if not newer:
        s=s.replace('RenderTypes.entityCutout(', 'RenderTypes.entityCutoutNoCull(')
        s=s.replace('net.minecraft.client.renderer.state.level.CameraRenderState','net.minecraft.client.renderer.state.CameraRenderState')
    if short=='McFriendClient.java':
        s=s.replace('    private static KeyMapping toggleEyes;', '    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(net.donila.friend.McFriend.id("main"));\n    private static KeyMapping toggleEyes;').replace(', "category.mcfriend")',', CATEGORY)')
    if newer:
        s=re.sub(r'\bGuiGraphics\b','GuiGraphicsExtractor',s)
    in_gui=any(x in path for x in ('/skills/','/wheel/')) or short in ('BubbleHud.java','BoryaBagScreen.java','MarkScreen.java','ОкноБориScreen.java','GuiCanvas.java')
    if in_gui:
        s=s.replace('import com.mojang.blaze3d.vertex.BufferUploader;', '').replace('import com.mojang.blaze3d.vertex.VertexSorting;', '').replace('import net.minecraft.client.gui.GuiSpriteManager;', '')
        s=re.sub(r'(?m)^import com\.mojang\.blaze3d\.platform\.GlStateManager(?:\.[^;]+)?;', '',s)
        s=s.replace('import com.mojang.blaze3d.platform.TextureUtil;', '')
        s=s.replace('import com.mojang.blaze3d.vertex.VertexFormat.Mode;', '')
        if 'GuiCanvas' in s or 'GuiGraphics' in s:
            s=s.replace('\n\nimport ', '\n\nimport net.donila.friend.client.GuiCanvas;\nimport ',1)
        # Most old drawing code builds a pre-multiplied matrix for sprite animation.
        s=re.sub(r'(\w+)\.pose\(\)\.last\(\)\.pose\(\)',r'GuiCanvas.matrix(\1)',s)
        s=s.replace('pose.last().pose()', 'GuiCanvas.matrix(pose)')
        if '/skills/' in path or '/wheel/' in path or short=='ОкноБориScreen.java':
            s=s.replace('import com.mojang.blaze3d.vertex.PoseStack;','import org.joml.Matrix3x2fStack;').replace('PoseStack pose','Matrix3x2fStack pose')
        s=s.replace('.pushPose()', '.pushMatrix()').replace('.popPose()', '.popMatrix()')
        s=re.sub(r'(pose(?:\(\))?)\.translate\((.*), (.*), (?:0\.0[F]?|[1-9]\d*\.0F)\);',r'\1.translate((float)(\2), (float)(\3));',s)
        s=re.sub(r'(pose(?:\(\))?)\.scale\((.*), (.*), 1\.0F\);',r'\1.scale((float)(\2), (float)(\3));',s)
        s=re.sub(r'\.mulPose\(Axis\.ZP\.rotation\(([^;]*)\)\)\;',r'.rotate(\1);',s)

        s=s.replace('RenderSystem.setShaderColor(', 'GuiCanvas.color(')
        s=re.sub(r'(?m)^\s*(?:RenderSystem\.(?:enableBlend|disableBlend|defaultBlendFunc)\(\)|(?:g|context)\.flush\(\));','',s)
        for name in ('keyPressed','keyReleased'):
            s=s.replace(name+'(int keyCode, int scanCode, int modifiers) {',name+'(net.minecraft.client.input.KeyEvent event) {\n        int keyCode=event.key(), scanCode=event.scancode(), modifiers=event.modifiers();')
            s=s.replace('super.'+name+'(keyCode, scanCode, modifiers)','super.'+name+'(event)')
        s=s.replace('.matches(keyCode, scanCode)', '.matches(event)')
        for name in ('mouseClicked','mouseDragged','mouseReleased'):
            tail = ', double deltaX, double deltaY' if name=='mouseDragged' else ''
            args = ', deltaX, deltaY' if name=='mouseDragged' else (', doubleClick' if name=='mouseClicked' else '')
            s=s.replace(name+'(double mouseX, double mouseY, int button'+tail+') {', name+'(net.minecraft.client.input.MouseButtonEvent event'+(', boolean doubleClick' if name=='mouseClicked' else tail)+') {\n        double mouseX=event.x(),mouseY=event.y(); int button=event.button();')
            s=s.replace('super.'+name+'(mouseX, mouseY, button'+(', deltaX, deltaY' if name=='mouseDragged' else '')+')','super.'+name+'(event'+args+')')
        s=s.replace('public void resize(Minecraft client, int width, int height)', 'public void resize(int width, int height)').replace('.resize(client, width, height)', '.resize(width, height)')
        s=s.replace('this.minecraft.getWindow().getWindow()', 'this.minecraft.getWindow()')
        s=s.replace('Minecraft.getInstance().getWindow().getWindow()', 'Minecraft.getInstance().getWindow()')
        s=re.sub(r'\.blitSprite\((?!net\.minecraft\.client\.renderer\.RenderPipelines\.)', '.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,',s)
        s=re.sub(r'\.blit\((?!net\.minecraft\.client\.renderer\.RenderPipelines\.)', '.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,',s)
        if short=='BoryaBagScreen.java':
            s=re.sub(r'(context\.blit\([^;]+?)\);',r'\1,256,256);',s)
            s=s.replace('int left, int top, int button)', 'int left, int top)').replace('left, top, button)','left, top)')
        if newer:
            for a,b in (('renderBg','extractBackground'), ('renderLabels','extractLabels'), ('renderTooltip','extractTooltip'),('renderBackground','extractBackground'),('renderEntityInInventoryFollowsMouse','extractEntityInInventoryFollowsMouse'),('renderItem','item'),('drawCenteredString','centeredText'),('drawString','text'),('renderOutline','outline')):
                s=re.sub(r'\b'+a+r'\b',b,s)
            s=re.sub(r'(?:\brender(?=\(GuiGraphicsExtractor)|(?<=super\.)render(?=\()|(?<=родитель\.)render(?=\())','extractRenderState',s)
        graf = 'GuiGraphicsExtractor' if newer else 'GuiGraphics'
        s=re.sub(r'(public void (?:render|extractRenderState)\('+graf+r' (\w+), int \w+, int \w+, float \w+\) \{)',r'\1\n        GuiCanvas.begin(\2);',s)
        if newer and short=='SkillsScreen.java':
            s=s.replace('g.submitEntityRenderState(', 'g.entity(')
        if short=='GuiCanvas.java':
            s=s.replace('        var p = g.pose();','        return matrix(g.pose());\n    }\n    public static Matrix4f matrix(org.joml.Matrix3x2f p) {')
        s=legacy_drawing(s)
    if short in ('BranchScreen.java','MineScreen.java','FightScreen.java'):
        s=re.sub(r'pose.translate\(([^,]+), ([^,]+), z\);',r'pose.translate(\1, \2);',s)
        s=s.replace('pose.translate(0.0F, 0.0F, 30 + 30 * слой++);', 'слой++;')
        s=re.sub(r'pose.mulPose\(Axis.ZP.rotationDegrees\(([^;]+)\)\);',r'pose.rotate((float)Math.toRadians(\1));',s)
        s=s.replace('g.drawManaged(() -> {', '((Runnable)() -> {')
        if '((Runnable)' in s:
            start=s.index('((Runnable)'); i=s.index('{',start)+1; d=1
            while d: d+=(s[i]=='{')-(s[i]=='}'); i+=1
            s=s[:i+1]+'.run()'+s[i+1:]
        s=s.replace('TooltipRenderUtil.renderTooltipBackground(g, x, y, w, h, 0)', 'TooltipRenderUtil.'+('extractTooltipBackground' if newer else 'renderTooltipBackground')+'(g, x, y, w, h, null)')
        s=s.replace('tex, u, v, размер, размер, 0.0F, 0.0F, текстура, текстура, текстура, текстура','tex, u, v, 0.0F, 0.0F, размер, размер, текстура, текстура, текстура, текстура')
    if short=='McFriendClient.java':
        s=s.replace('private static final KeyMapping.Category CATEGORY','public static final KeyMapping.Category CATEGORY')
    s=s.replace(', "category.mcfriend")', ', net.donila.friend.client.McFriendClient.CATEGORY)')
    s=s.replace('.getWindow().getWindow()', '.getWindow()').replace('long окно = игра.getWindow();','var окно = игра.getWindow();')
    s=s.replace('GLFW.glfwGetMouseButton(окно,','GLFW.glfwGetMouseButton(окно.handle(),')
    s=s.replace('Screen.hasShiftDown()','Minecraft.getInstance().hasShiftDown()').replace('Screen.hasControlDown()','Minecraft.getInstance().hasControlDown()')
    s=s.replace('клавиша.matches(код, скан)','клавиша.matches(new net.minecraft.client.input.KeyEvent(код,скан,моды))')
    if newer:
        s=re.sub(r'\.displayClientMessage\(([^;]*?),\s*(true|false)\s*\);',lambda m:('.sendOverlayMessage(' if m[2]=='true' else '.sendSystemMessage(')+m[1]+');',s)
        s=s.replace('GameType.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(),','GameType.SURVIVAL, new LevelSettings.DifficultySettings(Difficulty.NORMAL,false,false), true,')
        s=s.replace('Function<RegistryAccess, WorldDimensions>', 'Function<net.minecraft.core.HolderLookup.Provider, WorldDimensions>')
        s=s.replace('.extractTooltip(this.font', '.setTooltipForNextFrame(this.font').replace('.renderItemDecorations(', '.itemDecorations(')
        s=s.replace('SoundEvents.ITEM_BREAK,', 'SoundEvents.ITEM_BREAK.value(),').replace('SoundEvents.GENERIC_EAT,','SoundEvents.GENERIC_EAT.value(),')
        s=s.replace('SoundEvents.CAT_PURREOW,','SoundEvents.CAT_PURREOW_BABY.value(),').replace('SoundEvents.CHICKEN_AMBIENT,','SoundEvents.CHICKEN_AMBIENT_BABY.value(),')
        s=s.replace('super(menu, твой, title);','super(menu, твой, title,176,204);').replace('this.imageHeight = 204;','')
    s=s.replace('игра.fpsString', 'игра.getFps()').replace('new MultiLineEditBox(this.font, слева, сверху, ширина, 80, Component.empty(), this.title)', 'MultiLineEditBox.builder().setX(слева).setY(сверху).build(this.font,ширина,80,this.title)')
    s=s.replace('з.getLocation()', 'з.location()')
    s=s.replace('g.setColor(', 'GuiCanvas.color(')
    if short=='МирКопия.java':
        s=s.replace('registryOrThrow(', 'lookupOrThrow(').replace('new LevelChunkSection(места)', 'new LevelChunkSection(Minecraft.getInstance().level.palettedContainerFactory())')
        s=s.replace('getMinBuildHeight()', 'getMinY()')
        if newer: s=s.replace('    public float getShade(', '    public net.minecraft.world.level.CardinalLighting cardinalLighting() { return Minecraft.getInstance().level.cardinalLighting(); }\n    public float getShade(')
    if short=='СуществаВОкне.java':
        s=s.replace('BuiltInRegistries.ENTITY_TYPE.get(', 'BuiltInRegistries.ENTITY_TYPE.getValue(').replace('вид.create(мир)', 'вид.create(мир,net.minecraft.world.entity.EntitySpawnReason.LOAD)')
    if not newer:
        s=s.replace('.addGuiElement(','.submitGuiElement(').replace('context.renderTooltip(this.font','context.setTooltipForNextFrame(this.font')
        s=s.replace('new GameRules()', 'new GameRules(net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS)')
    s=s.replace('Function<RegistryAccess, WorldDimensions>', 'Function<net.minecraft.core.HolderLookup.Provider, WorldDimensions>')
    s=s.replace('SoundEvents.ITEM_BREAK,','SoundEvents.ITEM_BREAK.value(),').replace('SoundEvents.GENERIC_EAT,','SoundEvents.GENERIC_EAT.value(),')
    if newer and short=='BoryaBagScreen.java':
        s=s.replace('protected void extractBackground(GuiGraphicsExtractor context, float delta, int mouseX, int mouseY) {','@Override public void extractBackground(GuiGraphicsExtractor context,int mouseX,int mouseY,float delta) {\n        super.extractBackground(context,mouseX,mouseY,delta);')
    if newer and short=='McFriendClient.java':
        s=re.sub(r'client.player.displayClientMessage\((Component.literal\(switch.*?\}\)), true\);',r'client.player.sendOverlayMessage(\1);',s,flags=re.S)
    if version in ('26.2','26.3'):
        s=s.replace('import com.mojang.blaze3d.vertex.Tesselator;', '')
        s=s.replace('.setScreen(','.gui.setScreen(')
        s=re.sub(r'\.screen\b(?!\s*\()', '.gui.screen()',s)
        s=s.replace('игра.options.hideGui', 'игра.gui.hud.isHidden()').replace('(GuiTexts)игра.gui;', '(GuiTexts)(Object)игра.gui.hud;')
        if short=='CompanionRenderState.java':
            s=re.sub(r'\(offhand.is\(ItemTags.SMALL_FLOWERS\) \|\| offhand.is\(ItemTags.TALL_FLOWERS\)\)|offhand.is\(net.minecraft.tags.TagKey.create\(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.withDefaultNamespace\("flowers"\)\)\)', 'offhand.getItem() instanceof net.minecraft.world.item.BlockItem flower && flower.getBlock() instanceof net.minecraft.world.level.block.FlowerBlock',s)
    if version=='26.3':
        if in_gui:
            # SDL reports its native button codes in MouseButtonEvent. Leave the event
            # intact for vanilla widgets and compare custom controls to Minecraft's constants.
            for old, name in ((0, 'LEFT'), (1, 'RIGHT')):
                s = re.sub(r'\bbutton (==|!=) ' + str(old) + r'\b',
                           r'button \1 com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_' + name, s)
        s=s.replace('event.scancode()', 'event.keycode()').replace('Type.KEYSYM', 'Type.KEYBOARD')
        for code,name in [(75,'K'),(72,'H'),(66,'B'),(82,'R'),(79,'O'),(295,'F6'),(296,'F7'),(297,'F8'),(298,'F9')]:
            s=s.replace('Type.KEYBOARD, '+str(code)+',', 'Type.KEYBOARD, com.mojang.blaze3d.platform.InputConstants.KEY_'+name+',')
        s=s.replace('InputConstants.isKeyDown(игра.getWindow(), ', 'InputConstants.isKeyDown(').replace('InputConstants.isKeyDown(окно, ', 'InputConstants.isKeyDown(')
        s=s.replace('keyCode == 257 || keyCode == 335', 'keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER')
        s=s.replace('NativeImage.read(Format.RGBA, in)','NativeImage.read(in)').replace('SoundEvents.HOE_TILL,','SoundEvents.HOE_TILL.value(),')
        if short in ('WalkerRenderer.java','Bubbles.java','Heads.java'): s=s.replace('.mulPose(','.rotate(')
    return s
