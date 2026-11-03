package srpmixins.compat.hordes;

import com.google.gson.JsonObject;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.smileycorp.atlas.api.data.DataType;
import net.smileycorp.hordes.common.HordesLogger;
import net.smileycorp.hordes.config.data.values.ValueGetter;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.Random;

public class ParasiteKillGetter implements ValueGetter<Integer> {

	@Override
	public Integer get(World level, EntityLivingBase entity, EntityPlayerMP player, Random rand) {
		return SRPSaveDataInterface.get(level, player, null, EnumSRPSaveDataMethod.GET_POINTS).getTotalKills(level.provider.getDimension());
	}
	
	public static <T extends Comparable<T>> ValueGetter deserialize(JsonObject object, DataType<T> type) {
		try {
			return new ParasiteKillGetter();
		} catch (Exception e) {
			HordesLogger.logError("invalid value for srparasites:kills", e);
		}
		return null;
	}
	
}
