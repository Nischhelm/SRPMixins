package srpmixins.compat.hordes;

import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.google.gson.JsonObject;
import net.smileycorp.atlas.api.data.DataType;
import net.smileycorp.hordes.common.HordesLogger;
import net.smileycorp.hordes.common.event.HordePlayerEvent;
import net.smileycorp.hordes.config.data.hordeevent.HordeContext;
import net.smileycorp.hordes.config.data.values.ValueGetter;

public class ParasiteNodesGetter implements ValueGetter<Integer> {

	@Override
	public Integer get(HordeContext<? extends HordePlayerEvent> ctx) {
		return SRPWorldData.get(ctx.getWorld()).getNodes("x").size();
	}
	
	public static <T extends Comparable<T>> ValueGetter deserialize(JsonObject object, DataType<T> type) {
		try {
			return new ParasiteNodesGetter();
		} catch (Exception e) {
			HordesLogger.logError("invalid value for srparasites:nodes", e);
		}
		return null;
	}
	
}
