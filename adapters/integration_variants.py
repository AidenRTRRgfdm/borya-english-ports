import hashlib, json, re
from pathlib import Path
TRANSLATION=json.loads((Path(__file__).resolve().parents[1]/".build/translation.json").read_text())
def transform(path,s,v):
    cls=path.removesuffix('.java')
    if '/fabric/client/' in cls: cls=cls.replace('/fabric/client/','/client/')
    replacements=TRANSLATION.get(cls,{})
    # Source literals stay distinct from Cyrillic Java identifiers and NBT keys.
    if replacements:
        def translate(m):
            try: value=json.loads(m.group(0))
            except ValueError: return m.group(0)
            key=hashlib.sha256(value.encode("utf-8","surrogatepass")).hexdigest()
            return json.dumps(replacements[key],ensure_ascii=False) if key in replacements else m.group(0)
        s=re.sub(r'"(?:[^"\\]|\\.)*"',translate,s)
    f=path.split('/')[-1]; modern=v!='1.21.11'; later=v in ('26.2','26.3')
    if f=='BoryaEntity.java':
        s=s.replace('public void tick() {','public void tick() {\n        net.donila.friend.extra.Dialogue.observe(this);',1)
    if f=='McFriendFabric.java':
        s=s.replace('McFriend.init();','McFriend.init();\n        net.donila.friend.extra.FunBorya.register();\n        net.donila.friend.extra.Dialogue.register();\n        net.donila.friend.extra.ExtraCommands.register();')
    if modern and ('/platform/' in path or '/fabric/' in path):
        s=s.replace('GuiGraphics','GuiGraphicsExtractor').replace('v1.world.WorldRender','v1.level.LevelRender').replace('WorldRenderContext','LevelRenderContext').replace('WorldRenderEvents.BEFORE_ENTITIES','LevelRenderEvents.COLLECT_SUBMITS').replace('context.matrices()','context.poseStack()').replace('context.consumers()','context.bufferSource()').replace('context.commandQueue()','context.submitNodeCollector()')
        s=s.replace('.keybinding.v1.KeyBindingHelper','.keymapping.v1.KeyMappingHelper').replace('KeyBindingHelper.registerKeyBinding','KeyMappingHelper.registerKeyMapping').replace('KeyBindingHelper.getBoundKeyOf','KeyMappingHelper.getBoundKeyOf')
        s=s.replace('ServerEntityWorldChangeEvents','ServerEntityLevelChangeEvents').replace('AFTER_PLAYER_CHANGE_WORLD','AFTER_PLAYER_CHANGE_LEVEL').replace('ServerWorldEvents','ServerLevelEvents').replace('END_WORLD_TICK','END_LEVEL_TICK')
        s=s.replace('itemgroup.v1.ItemGroupEvents','creativetab.v1.CreativeModeTabEvents').replace('ItemGroupEvents.modifyEntriesEvent','CreativeModeTabEvents.modifyOutputEvent').replace('playS2C()','clientboundPlay()').replace('playC2S()','serverboundPlay()').replace('ClientCommandManager','ClientCommands')
    if later and f in ('Client.java','FabricClient.java'):
        s=s.replace('import net.minecraft.client.renderer.MultiBufferSource;','').replace('        MultiBufferSource consumers();','')
        s=re.sub(r'        @Override\s+public MultiBufferSource consumers\(\) \{[^}]+\}','',s)
    if f=='ParticleLightFromWindow.java' and modern:
        s=s.replace('getLightColor','getLightCoords').replace('LevelRenderer.getLightCoords(МирКопия.ОН, где)','net.minecraft.util.LightCoordsUtil.getLightCoords(МирКопия.ОН, где)')
    if f=='ServerLevelToWindow.java':s=s.replace('@Nullable Player кто','@Nullable net.minecraft.world.entity.Entity кто')
    if f=='FabricClient.java':
        if later:s=s.replace('collectPerFrameGizmos()', 'collectPerFrameRenderThreadGizmos()').replace('gameRenderer.getMainCamera()', 'gameRenderer.mainCamera()')
        if v=='26.3':s=s.replace('key.scancode()','key.keycode()')
    if f=='GuiTexts.java' and later:s=s.replace('net.minecraft.client.gui.Gui;', 'net.minecraft.client.gui.Hud;').replace('@Mixin(Gui.class)','@Mixin(Hud.class)')
    if f=='ParticleLightFromWindow.java':
        if modern and not later:s=s.replace('net.minecraft.util.LightCoordsUtil.getLightCoords','LevelRenderer.getLightCoords')
        if later:s=s.replace('getInstance().screen','getInstance().gui.screen()')
    if f in ('BedPawRenderer.java','ВерстакПризрак.java','BoxRenderer.java','EyesDebugRenderer.java','PathDebugRenderer.java','RouteDebugRenderer.java'):
        s=s.replace('context.camera().getPosition()','context.camera().position()')
        if modern:s=s.replace('RenderTypes.entityCutoutNoCull','RenderTypes.entityCutout').replace('LevelRenderer.getLightColor','LevelRenderer.getLightCoords')
        if later:s=s.replace('LevelRenderer.getLightCoords','net.minecraft.util.LightCoordsUtil.getLightCoords')
    if f=='ВерстакПризрак.java' and modern:
        s=re.sub(r'context.submitNodes\(\).submitBlock\(стопка,верстак,(.*?),OverlayTexture.NO_OVERLAY,0\);',
            r'var state = new net.minecraft.client.renderer.block.BlockModelRenderState(); mc.getBlockModelResolver().update(state,верстак,net.minecraft.client.renderer.block.model.BlockDisplayContext.create()); state.submit(стопка,context.submitNodes(),\1,OverlayTexture.NO_OVERLAY,0);',s)
    if f=='ВерстакПризрак.java' and modern:s=s.replace('mc.getBlockModelResolver()', 'new net.minecraft.client.renderer.block.BlockModelResolver(mc.getModelManager())')
    if f=='Waypoints.java' and not modern:s=s.replace('McFriend.id("waypoints")','"mcfriend_waypoints"')
    if f=='PlacedRenderer.java' and modern:
        s=s.replace('.displayClientMessage(','.sendOverlayMessage(')
        s=re.sub(r'\),\s+true\s+\);', '));',s)
    return s
