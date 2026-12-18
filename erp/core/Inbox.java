package erp.core;

import java.util.ArrayList;
import java.util.List;

class Inbox implements NotificationMechanism {
	@java.io.Serial
	private static final long serialVersionUID = 202612181200L;
	private final List<Notification> _notifications = new ArrayList<>();

	@Override
	public void send(Notification notification) { _notifications.add(notification); }

	List<Notification> takeAll() {
		List<Notification> taken = new ArrayList<>(_notifications);
		_notifications.clear();
		return taken;
	}
}
