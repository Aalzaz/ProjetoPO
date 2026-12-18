package erp.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

class DeadlineSplit extends SplitStrategy {
	@java.io.Serial
	private static final long serialVersionUID = 202612181200L;

	//Getters--------------------------------------------------------------------------------------

	@Override
	String name() { return "PRAZO"; }

	//---------------------------------------------------------------------------------------------

	@Override
	List<List<PurchaseLine>> split(Collection<PurchaseLine> lines) {
		double average = averageDeadline(lines);
		List<List<PurchaseLine>> groups = new ArrayList<>();
		List<PurchaseLine> together = new ArrayList<>();
		groups.add(together);
		for (PurchaseLine line : lines) {
			if (line.product().baseDeliveryTime() <= average) {
				together.add(line);
			} else {
				List<PurchaseLine> alone = new ArrayList<>();
				alone.add(line);
				groups.add(alone);
			}
		}
		return groups;
	}

	private double averageDeadline(Collection<PurchaseLine> lines) {
		double total = 0;
		for (PurchaseLine line : lines)
			total += line.product().baseDeliveryTime();
		return total / lines.size();
	}
}
