package erp.core;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

abstract class SplitStrategy implements Serializable {
	@java.io.Serial
	private static final long serialVersionUID = 202612181200L;

	abstract String name();

	abstract List<List<PurchaseLine>> split(Collection<PurchaseLine> lines);
}
