package erp.app.basket;

import erp.app.exception.NotEnoughInventoryException;
import erp.core.ErpManager;
import erp.core.Basket;
import erp.core.exception.InvalidBasketInPurchaseException;
import erp.core.exception.SupplyLimitException;
import pt.tecnico.uilib.menus.CommandException;

class DoCheckout extends BasketCommand {

	DoCheckout(ErpManager manager, Basket basket) {
		super(Label.CHECKOUT, manager, basket);
	}

	@Override
	public boolean isLast() {
		return true;
	}

	@Override
	public boolean isValid() {
		return _receiver.canCheckout();
	}

	@Override
	protected final void execute() throws CommandException {
		try {
			_display.popup(_manager.checkout(_receiver).details());
		} catch (SupplyLimitException e) {
			throw new NotEnoughInventoryException(e.productId());
		} catch (InvalidBasketInPurchaseException e) {
			_display.popup(e.getMessage());
		}
	}
}
