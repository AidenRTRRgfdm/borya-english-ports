import re

def transform(path,s,v):
    if "/client/okno/" in path:
        from okno_variants import transform as okno
        return okno(path,s,v)
    if '/debug/' not in path: return s
    if v!='1.21.11':
        receivers=('((ServerLevel)б.level()).getServer().overworld()', 'б.level().getServer().overworld()', 'this.мир.getServer().overworld()', 'с.мир.getServer().overworld()', 'мир.getServer().overworld()', 'сервер.overworld()', 'верхний', 'верх', 'мир')
        for receiver in receivers:
            for old,new in [('setWeatherParameters','weather'),('setDayTime','setTime')]:
                s=s.replace(receiver+'.'+old+'(', 'DebugStorage.'+new+'('+receiver+', ')
        s=s.replace('данные.isRaining()', 'верхний.getWeatherData().isRaining()').replace('данные.isThundering()', 'верхний.getWeatherData().isThundering()').replace('данные.getRainTime()', 'верхний.getWeatherData().getRainTime()').replace('данные.getClearWeatherTime()', 'верхний.getWeatherData().getClearWeatherTime()')
        if path.endswith('ПроверкаДвенадцатое.java'): s=s.replace('кусок.x + dx, кусок.z + dz', 'кусок.x() + dx, кусок.z() + dz')
        if path.endswith('DebugStorage.java'):
            s=s.rstrip()[:-1]+'''
    static void weather(net.minecraft.server.level.ServerLevel level, int clearTicks, int weatherTicks, boolean rain, boolean thunder) {
        var weather = level.getWeatherData();
        weather.setClearWeatherTime(clearTicks);
        weather.setRainTime(weatherTicks);
        weather.setThunderTime(weatherTicks);
        weather.setRaining(rain);
        weather.setThundering(thunder);
    }

    static void setTime(net.minecraft.server.level.ServerLevel level, long time) {
        var clock = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK).getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD);
        level.clockManager().setTotalTicks(clock, time);
    }
}
'''
        s=re.sub(r'\b(p|центр|середина)\.(x|z)\b(?!\()',r'\1.\2()',s) if path.endswith('ОтметкаМир.java') else s
    if v in ('26.2','26.3'):
        s=re.sub(r'\bEntityType\.([A-Z][A-Z0-9_]+)\b',r'net.minecraft.world.entity.EntityTypes.\1',s)
        s=re.sub(r'\bBlocks\.(WHITE|BLUE|BROWN|RED|YELLOW|GREEN|LIME)_(BED|WOOL|CARPET|CONCRETE|BANNER)\b',lambda m:'Blocks.'+m[2]+'.'+m[1].lower()+'()',s)
        s=s.replace('EntityType.byString(з.тип())', 'BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(з.тип()))')
        s=s.replace('Items.RED_BED','Items.BED.red()').replace('Items.RED_CARPET','Items.CARPET.red()')
        s=s.replace('BlockTags.COAL_ORES','DebugStorage.COAL_ORES').replace('BlockTags.SAPLINGS','DebugStorage.SAPLINGS')
        s=s.replace('DripstoneThickness','SpeleothemThickness')
    if v=='26.3':
        s=s.replace('ConfiguredFeature<?, ?>','Feature').replace('ConfiguredFeature','Feature').replace('Registries.CONFIGURED_FEATURE','Registries.FEATURE')
        if path.endswith('HomePlots.java'):
            s=s.replace('.getFrontText()', '.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).asMutable()').replace('.setMessage(', '.setLine(')
            s=s.replace('Component.literal("жёлтая — не знаю")),\n                true', 'Component.literal("жёлтая — не знаю")).asImmutable(),\n                net.minecraft.world.level.block.entity.SignTextSlot.FRONT')
        s=s.replace('п.актёр.swing(InteractionHand.MAIN_HAND);','п.актёр.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);')
        s=s.replace('.setInvulnerable(','.setPermanentlyInvulnerable(')
    return s
