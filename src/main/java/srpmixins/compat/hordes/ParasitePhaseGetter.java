package srpmixins.compat.hordes;

import com.google.gson.JsonObject;
import net.smileycorp.atlas.api.data.DataType;
import net.smileycorp.hordes.common.HordesLogger;
import net.smileycorp.hordes.common.event.HordePlayerEvent;
import net.smileycorp.hordes.config.data.hordeevent.HordeContext;
import net.smileycorp.hordes.config.data.values.ValueGetter;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

public class ParasitePhaseGetter implements ValueGetter<Integer> {
	@Override
	public Integer get(HordeContext<? extends HordePlayerEvent> ctx) {
		return (int) SRPSaveDataInterface.get(ctx.getWorld(), ctx.getPlayer(), null, EnumSRPSaveDataMethod.GET_PHASE).getEvolutionPhase(ctx.getWorld().provider.getDimension());
	}
	
	public static <T extends Comparable<T>> ValueGetter deserialize(JsonObject object, DataType<T> type) {
		try {
			return new ParasitePhaseGetter();
		} catch (Exception e) {
			HordesLogger.logError("invalid value for srparasites:phase", e);
		}
		return null;
	}
	
}
