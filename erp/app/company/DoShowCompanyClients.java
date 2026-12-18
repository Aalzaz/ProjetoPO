package erp.app.company;

import erp.app.exception.UnknownCompanyKeyException;
import erp.core.ErpManager;
import erp.core.exception.UnknownCompanyException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

class DoShowCompanyClients extends Command<ErpManager> {

	DoShowCompanyClients(ErpManager receiver) {
		super(Label.SHOW_COMPANY_CLIENTS, receiver);
		addIntegerField("companyId", Prompt.companyId());
	}

	@Override
	protected final void execute() throws CommandException {
		try {
			_display.addAll(_receiver.getCompanyClients(integerField("companyId")));
		} catch (UnknownCompanyException e) {
			throw new UnknownCompanyKeyException(integerField("companyId"));
		}
	}
}
