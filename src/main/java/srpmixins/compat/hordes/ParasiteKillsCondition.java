package srpmixins.compat.hordes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.smileycorp.atlas.api.data.ComparableOperation;
import net.smileycorp.atlas.api.data.DataType;
import net.smileycorp.hordes.common.HordesLogger;
import net.smileycorp.hordes.common.event.HordePlayerEvent;
import net.smileycorp.hordes.config.data.hordeevent.HordeContext;
import net.smileycorp.hordes.config.data.conditions.Condition;
import net.smileycorp.hordes.config.data.values.ValueGetter;

public class ParasiteKillsCondition implements Condition {

	protected final ValueGetter<Integer> actualKills;
	protected final ComparableOperation operation;
	protected final ValueGetter<Integer> comparisonKills;

	private ParasiteKillsCondition(ComparableOperation operation, ValueGetter<Integer> value) {
		this.actualKills = new ParasiteKillGetter();
		this.operation = operation;
		this.comparisonKills = value;
	}

	public boolean apply(HordeContext<? extends HordePlayerEvent> ctx) {
		return this.operation.apply(this.actualKills.get(ctx), this.comparisonKills.get(ctx));
	}

	public static ParasiteKillsCondition deserialize(JsonElement json) {
		try {
			JsonObject obj = json.getAsJsonObject();
			ComparableOperation operation = ComparableOperation.of(obj.get("operation").getAsString());
			ValueGetter<Integer> value = ValueGetter.readValue(DataType.INT,  obj.get("value"));
			return new ParasiteKillsCondition(operation, value);
		} catch(Exception e) {
			HordesLogger.logError("Incorrect parameters for condition srpmixins:kills", e);
		}
		return null;
	}

}
