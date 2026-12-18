package erp.app.basket;

import erp.core.ErpManager;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;

class DoSetModality extends BasketCommand {

	DoSetModality(ErpManager manager, Basket basket) {
		super(Label.SET_MODALITY, manager, basket);
		addOptionField("modality", Prompt.modality(), manager.modalities());
	}

	@Override
	public boolean isValid() {
		return _manager.hasModalities();
	}

	@Override
	protected final void execute() throws CommandException {
		_manager.setModality(_receiver, optionField("modality"));
	}
}
