package erp.app.basket;

import erp.core.ErpManager;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;

class DoAddService extends BasketCommand {

	DoAddService(ErpManager manager, Basket basket) {
		super(Label.ADD_SERVICE, manager, basket);
		addOptionField("service", Prompt.serviceToAdd(), manager.additionalServices());
	}

	@Override
	protected final void execute() throws CommandException {
		_manager.addService(_receiver, optionField("service"));
	}
}
