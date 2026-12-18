package erp.core;

import java.io.Serializable;

interface OrderObserver extends Serializable {
	void update(Notification notification);
}
