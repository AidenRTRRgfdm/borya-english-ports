"""Adapt the native offscreen world camera and its packets to each client render API."""
def transform(path,s,v):
    if '/client/okno/' not in path: return s
    f=path.split('/')[-1]
    old=v=='1.21.11'; late=v in ('26.2','26.3')
    if f=='КамераБори.java':
        if not late:
            factory='SpecialGuiElementRegistry' if old else 'PictureInPictureRendererRegistry'
            accessor='vertexConsumers' if old else 'bufferSource'
            s=s.replace('public КамераБори() { super(); }','public КамераБори(net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers) { super(buffers); }')
            s=s.replace('PictureInPictureRendererRegistry',factory).replace('new КамераБори()',f'new КамераБори(context.{accessor}())')
            s=s.replace('Frame frame,PoseStack pose,SubmitNodeCollector collector){','Frame frame,PoseStack pose){\n        var features = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();\n        SubmitNodeCollector collector=features.getSubmitNodeStorage();')
            s=s.replace('    }\n    private static void weather(', '        features.renderAllFeatures();\n    }\n    private static void weather(')
        if old:
            s=s.replace('net.minecraft.client.renderer.block.dispatch.BlockStateModelPart','net.minecraft.client.renderer.block.model.BlockModelPart').replace('BlockStateModelPart','BlockModelPart').replace('net.minecraft.client.resources.model.geometry.BakedQuad','net.minecraft.client.renderer.block.model.BakedQuad')
            s=s.replace('.getModelManager().getBlockStateModelSet().get(state)', '.getBlockRenderer().getBlockModel(state)')
            s=s.replace('.materialInfo().tintIndex()', '.tintIndex()').replace('.materialInfo().sprite()', '.sprite()')
            s=s.replace('var tint=index<0?null:game.getBlockColors().getTintSource(state,index);','').replace('index<0||tint==null?0xffffff:tint.colorInWorld(state,world,pos)','index<0?0xffffff:game.getBlockColors().getColor(state,world,pos,index)')
            s=s.replace('addPicturesInPictureState(', 'submitPicturesInPictureState(')
        if v=='26.3': s=s.replace('pose.mulPose(rotation)','pose.rotate(rotation)')
        if late:
            s=s.replace('tryExtractRenderState(e,tick,null)','tryExtractRenderState(e,tick,null,false)')
    if v=='26.3' and f=='МирКопия.java':
        s=s.replace('блок.blocksMotion()', '!блок.getCollisionShape(this,new BlockPos(x,(sy << 4) + ly,z)).isEmpty()')
    if v=='26.3' and f=='СуществаВОкне.java':
        a=s.index('            живое.oAttackAnim =');b=s.index('            живое.hurtTime',a)
        s=s[:a]+"""            if (с.замах() > 0 && (!живое.isSwinging() || с.замах() < живое.getSwingAnimation(1f))) {
                живое.swing(с.правой() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            }
"""+s[b:]
    return s
