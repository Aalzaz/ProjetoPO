package erp.app.basket;

import erp.core.ErpManager;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;

class DoSetSplitStrategy extends BasketCommand {

	DoSetSplitStrategy(ErpManager manager, Basket basket) {
		super(Label.SET_SPLIT_STRATEGY, manager, basket);
		addOptionField("strategy", Prompt.splitStrategy(), manager.splitStrategies());
	}

	@Override
	protected final void execute() throws CommandException {
		_manager.setSplitStrategy(_receiver, optionField("strategy"));
	}
}
