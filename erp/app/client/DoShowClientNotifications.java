package erp.app.client;

import erp.app.exception.UnknownClientKeyException;
import erp.core.ErpManager;
import erp.core.exception.UnknownClientException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

class DoShowClientNotifications extends Command<ErpManager> {

	DoShowClientNotifications(ErpManager receiver) {
		super(Label.SHOW_CLIENT_NOTIFICATIONS, receiver);
		addStringField("email", Prompt.clientId());
	}

	@Override
	protected final void execute() throws CommandException {
		try {
			_display.addAll(_receiver.takeNotifications(stringField("email")));
		} catch (UnknownClientException e) {
			throw new UnknownClientKeyException(stringField("email"));
		}
	}
}
