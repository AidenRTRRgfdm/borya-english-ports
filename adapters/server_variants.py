import re

def transform(path,s,version):
    if any('/'+folder+'/' in path for folder in ('client','platform','fabric','mixin')): return s
    if version=='1.21.11':
        s=s.replace('Identifier.withDefaultNamespace(name), factory','name, factory')
        s=s.replace('.entityTags()', '.getTags()')
        # This release uses a boolean flag for action-bar and chat messages alike.
        for method, flag in [('sendOverlayMessage','true'),('sendSystemMessage','false')]:
            s=re.sub(r'(\b(?:player|user|ты|игрок|кто|p|to|он|хозяин|любой|серверный|от|кому|далеко|context.getPlayer\(\)|listener|выбор\.от\(\)))\.'+method+r'\(([^;]*?)\);',lambda m:m[1]+'.displayClientMessage('+m[2]+', '+flag+');',s)
    else:
        s=s.replace('ChunkPos.asLong(', 'ChunkPos.pack(').replace('.getDayTime()', '.getOverworldClockTime()')
    if version != '1.21.11':
        s=modern(path,s,version)
    return s

def modern(path,s,version):
    if '/debug/' in path: return s
    f=path.split('/')[-1]
    s=re.sub(r'\bClickType\b','ContainerInput',s)
    s=s.replace('.getType().is(EntityTypeTags.', '.getType().builtInRegistryHolder().is(EntityTypeTags.')
    s=s.replace('.getChunkPos().toLong()', '.getChunkPos().pack()')
    s=s.replace('здесь.toLong()', 'здесь.pack()').replace('к.toLong()', 'к.pack()')
    s=s.replace('new ChunkPos(центр)', 'ChunkPos.containing(центр)').replace('new ChunkPos(где)', 'ChunkPos.containing(где)').replace('new ChunkPos(е.getValue())','ChunkPos.unpack(е.getValue())')
    s=re.sub(r'(chunkPosition\(\)|getChunkPos\(\)|\bц|\bсередина|\bч|\bкусок)\.(x|z)\b(?!\()',r'\1.\2()',s)
    s=s.replace('.assemble(вход, мир.registryAccess())','.assemble(вход)')
    s=s.replace('мир.getLevelData().isThundering()', 'мир.isThundering()').replace('мир.getLevelData().isRaining()', 'мир.isRaining()').replace('мир.random.', 'мир.getRandom().')
    for tone in ('HURT','PURR'):
        s=s.replace('SoundEvents.CAT_'+tone,'net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("entity.cat.'+tone.lower()+'"))')
    if f=='WalkerEntity.java':
        start=s.index('    public boolean updateFluidHeightAndDoFluidPushing(')
        end=s.index('    double водаУНог()',start)
        s=s[:start]+'''    @Override
    protected boolean updateFluidInteraction() {
        Vec3 before = this.getDeltaMovement();
        boolean wet = super.updateFluidInteraction();
        if (!wet || !this.isInWater() || this.isInLava()) return wet;
        Vec3 flow = this.getDeltaMovement().subtract(before);
        if (Moves.ВОДА_ЧИНИТЬ && this.водаУНог() < 0.3) {
            this.wasTouchingWater = false;
            this.setDeltaMovement(before);
            this.resetFallDistance();
            this.clearFire();
            return false;
        }
        if (Moves.ТЕЧЕНИЕ_ВДОЛЬ_ХОДА) {
            Vec3 along = this.вдольХода();
            this.setDeltaMovement(along == null ? before : before.add(along.scale(flow.dot(along) * Moves.ДОЛЯ_ТЕЧЕНИЯ)));
        } else this.setDeltaMovement(before.add(flow.scale(Math.min(1.0, Moves.ДОЛЯ_ТЕЧЕНИЯ))));
        return wet;
    }

'''+s[end:]
    if version in ('26.2','26.3'):
        s=re.sub(r'\bEntityType\.([A-Z][A-Z0-9_]+)\b',r'net.minecraft.world.entity.EntityTypes.\1',s)
        s=re.sub(r'\b(Blocks|Items)\.(WHITE|BLUE|BROWN|RED|YELLOW|GREEN|LIME)_(BED|WOOL|CARPET|CONCRETE|BANNER|STAINED_GLASS)\b',lambda m:m[1]+'.'+m[3]+'.'+m[2].lower()+'()',s)
        s=re.sub(r'\bBlockTags\.(COAL_ORES|REDSTONE_ORES|SAPLINGS|LAPIS_ORES|DIAMOND_ORES|EMERALD_ORES|FLOWERS)\b',lambda m:'net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,net.minecraft.resources.Identifier.withDefaultNamespace("'+m[1].lower()+'"))',s)
        s=s.replace('DripstoneThickness','SpeleothemThickness')
        s=s.replace('Blocks.WAXED_OXIDIZED_COPPER_BULB', 'Blocks.COPPER_BULB.waxed().oxidized()').replace('Blocks.WAXED_COPPER_BULB','Blocks.COPPER_BULB.waxed().unaffected()').replace('Blocks.WAXED_CHISELED_COPPER','Blocks.CHISELED_COPPER.waxed().unaffected()')
        s=s.replace('ItemTags.FLOWERS','net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.withDefaultNamespace("flowers"))')
        s=s.replace('где.getCenter()', 'net.minecraft.world.phys.Vec3.atCenterOf(где)').replace('.isInstantenous()', '.isInstantaneous()')
        if version=='26.2':
            s=s.replace('public void knockback(double strength, double x, double z)', 'public void knockback(double strength, double x, double z, DamageSource hit, float power, boolean resist)').replace('super.knockback(strength, x, z)', 'super.knockback(strength,x,z,hit,power,resist)')
            s=s.replace('protected void blockUsingItem(ServerLevel serverLevel, LivingEntity attacker)', 'protected void blockUsingItem(ServerLevel serverLevel, LivingEntity attacker, DamageSource hit, float amount)').replace('super.blockUsingItem(serverLevel, attacker)', 'super.blockUsingItem(serverLevel, attacker, hit, amount)')
            s=s.replace('кому.getZ());\n                                кому.hurtMarked','кому.getZ(), this.сдачиУдар(), 1f);\n                                кому.hurtMarked')
            s=re.sub(r'(\w+)\.knockback\((0\.[45]), who.getX\(\) - \1.getX\(\), who.getZ\(\) - \1.getZ\(\)\);',r'\1.knockback(\2, who.getX() - \1.getX(), who.getZ() - \1.getZ(), who.damageSources().mobAttack(who), сила);',s)
    if version=='26.3':
        s=s.replace('EnderMan','Enderman').replace('Vec3 to = motion.position();', 'Vec3 to = motion.target().position();')
        s=s.replace('public void onEquippedItemBroken(Item item, EquipmentSlot slot)', 'public void onEquippedItemBroken(ItemStack item, EquipmentSlot slot)').replace('this.кирка.сломалась(this, item)', 'this.кирка.сломалась(this, item.getItem())')
        s=s.replace('мир.fuelValues().burnDuration(this.былоТопливо.getDefaultInstance())','net.donila.friend.compat.GameData.burn(мир, печь, this.былоТопливо.getDefaultInstance())').replace('мир.fuelValues().burnDuration(s)','net.donila.friend.compat.GameData.burn(мир, печь, s)').replace('level.fuelValues().isFuel(s)','s.has(net.minecraft.core.component.DataComponents.COOKING_FUEL)')
        s=s.replace('BlockPos.withinManhattan(ноги, 4, 2, 4)', 'BlockPos.withinBoxByManhattanDistance(ноги, 4, 2, 4)').replace('(тип, место, ч) -> злых[0] < предел', '(тип, level, место, ч) -> злых[0] < предел')
        if f=='Structures.java':
            s=s.replace('мир.getStructureManager()','мир.getStructureTemplateManager()').replace('            мир.getChunkSource().randomState(),','            мир.getChunkSource().randomState().createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.EMPTY_UNCACHED),\n            мир.getChunkSource().randomState(),')
            s=s.replace('.getStructureWithPieceAt(где, постройка)', '.getStructureWithPieceAt(где.getX(), где.getY(), где.getZ(), постройка)').replace('.startsForStructure(new ChunkPos(cx + dx, cz + dz),', '.startsForStructure(cx + dx, cz + dz,')
        if f=='GameData.java':
            s=s.rstrip()[:-1]+'''
    public static int burn(net.minecraft.server.level.ServerLevel world, net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity furnace, ItemStack stack) {
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(world)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE, furnace.getBlockState())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, furnace)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(furnace.getBlockPos()))
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.CONTAINER, furnace)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CONTAINER_PROCESS);
        var context = new net.minecraft.world.level.storage.loot.LootContext.Builder(params).create(Optional.empty());
        return net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, net.minecraft.world.item.component.CookingFuel::burnTime, context, 0);
    }
}
'''
        s=s.replace('import net.minecraft.world.item.BedItem;', '').replace('.getItem() instanceof BedItem', '.is(net.minecraft.tags.ItemTags.BEDS)').replace('((BedItem)кровать.getItem()).getBlock()', 'net.minecraft.world.level.block.Block.byItem(кровать.getItem())')
        s=s.replace('import net.minecraft.world.item.AxeItem;', '').replace('чем.getItem() instanceof AxeItem', 'чем.is(net.minecraft.tags.ItemTags.AXES)')
        s=s.replace('this.вРуке && who.getOffhandItem().is(net.minecraft.tags.ItemTags.BEDS)', 'this.вРуке && who.getOffhandItem().is(net.minecraft.tags.ItemTags.BEDS)')
        s=re.sub(r'\.swing\((InteractionHand\.\w+)\)',r'.swing(\1, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true)',s)
        s=s.replace('super.swing(hand, updateSelf)', 'super.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, updateSelf)')
        s=s.replace('.blocksMotion()', '.isSolid()').replace('.isInstantenous()', '.isInstantaneous()').replace('.hurtMarked', '.needsSync').replace('placeItemBackInInventory(held)','placeItemBackInInventory(held, net.minecraft.util.Prediction.SERVER_ONLY)')
        if f in ('WalkerEntity.java','FriendEntity.java'):
            s=re.sub(r'        if \(this.swinging\) \{\n            this.swingTime\+\+;.*?        this.attackAnim = this.swingTime / 6.0F;','',s,flags=re.S)
        if f=='BoryaEntity.java':
            s=s.replace('public void startSleeping(BlockPos pos)', 'public boolean startSleeping(BlockPos pos)').replace('            super.startSleeping(pos);', '            return super.startSleeping(pos);')
            s=s.replace('public void knockback(double strength, double x, double z)', 'public void knockback(double strength, double x, double z, DamageSource hit, float power, boolean resist)').replace('super.knockback(strength, x, z)', 'super.knockback(strength,x,z,hit,power,resist)')
            s=s.replace('protected void blockUsingItem(ServerLevel serverLevel, LivingEntity attacker)', 'protected void blockUsingItem(ServerLevel serverLevel, LivingEntity attacker, DamageSource hit, float amount, boolean blocked)').replace('super.blockUsingItem(serverLevel, attacker)', 'super.blockUsingItem(serverLevel, attacker, hit, amount, blocked)')
            s=s.replace('кому.getZ());\n                                кому.needsSync','кому.getZ(), this.сдачиУдар(), 1f);\n                                кому.needsSync')
        if f=='Fight.java':
            s=re.sub(r'(\w+)\.knockback\((0\.[45]), who.getX\(\) - \1.getX\(\), who.getZ\(\) - \1.getZ\(\)\);',r'\1.knockback(\2, who.getX() - \1.getX(), who.getZ() - \1.getZ(), who.damageSources().mobAttack(who), сила);',s)
        for var in ('e','б'):
            s=s.replace(var+'.attackAnim,',var+'.getSwingAnimation(1f),').replace(var+'.swingingArm != InteractionHand.OFF_HAND', '('+var+'.getCurrentSwing() == null || '+var+'.getCurrentSwing().hand() != InteractionHand.OFF_HAND)')
        if f=='КуклаБори.java':
            s=re.sub(r'        this.oAttackAnim = .*?;\n        this.attackAnim = .*?;\n        this.swingingArm = (.*?);',r'        if (ф.замах() > 0 && !this.isSwinging()) this.swing(\1, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);',s)
    return s
