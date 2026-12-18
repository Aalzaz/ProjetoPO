package erp.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

class SingleOrderSplit extends SplitStrategy {
	@java.io.Serial
	private static final long serialVersionUID = 202612181200L;

	//Getters--------------------------------------------------------------------------------------

	@Override
	String name() { return "UNICA"; }

	//---------------------------------------------------------------------------------------------

	@Override
	List<List<PurchaseLine>> split(Collection<PurchaseLine> lines) {
		List<List<PurchaseLine>> groups = new ArrayList<>();
		groups.add(new ArrayList<>(lines));
		return groups;
	}
}
