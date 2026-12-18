package erp.core;

import java.io.Serializable;

interface NotificationMechanism extends Serializable {
	void send(Notification notification);
}
