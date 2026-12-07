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

public class ParasitePhaseCondition implements Condition {

	protected final ValueGetter<Integer> actualPhase;
	protected final ComparableOperation operation;
	protected final ValueGetter<Integer> comparisonPhase;

	private ParasitePhaseCondition(ComparableOperation operation, ValueGetter<Integer> value) {
		this.actualPhase = new ParasitePhaseGetter();
		this.operation = operation;
		this.comparisonPhase = value;
	}

	public boolean apply(HordeContext<? extends HordePlayerEvent> ctx) {
		return this.operation.apply(this.actualPhase.get(ctx), this.comparisonPhase.get(ctx));
	}

	public static ParasitePhaseCondition deserialize(JsonElement json) {
		try {
			JsonObject obj = json.getAsJsonObject();
			ComparableOperation operation = ComparableOperation.of(obj.get("operation").getAsString());
			ValueGetter<Integer> value = ValueGetter.readValue(DataType.INT,  obj.get("value"));
			return new ParasitePhaseCondition(operation, value);
		} catch(Exception e) {
			HordesLogger.logError("Incorrect parameters for condition srpmixins:phase", e);
		}
		return null;
	}

}
