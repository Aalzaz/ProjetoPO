package erp.app.basket;

import erp.app.exception.UnknownProductKeyException;
import erp.core.ErpManager;
import erp.core.Basket;
import erp.core.exception.ProductNotSuppliedException;
import erp.core.exception.SupplyLimitException;
import erp.core.exception.UnknownProductException;
import erp.core.exception.UnknownProductInBasketException;
import pt.tecnico.uilib.menus.CommandException;

class DoChangeProduct extends BasketCommand {

	DoChangeProduct(ErpManager manager, Basket basket) {
		super(Label.CHANGE_PRODUCT, manager, basket);
		addIntegerField("productId", Prompt.productToChange());
		addIntegerField("amount", Prompt.amountToChange());
	}

	@Override
	protected final void execute() throws CommandException {
		int productId = integerField("productId");
		try {
			int total = _manager.changeBasket(_receiver, productId, integerField("amount"));
			if (total == 0)
				_display.popup(Message.productRemoved(productId));
			else
				_display.popup(Message.productChanged(productId, total));
		} catch (UnknownProductException e) {
			throw new UnknownProductKeyException(productId);
		} catch (ProductNotSuppliedException e) {
			throw new erp.app.exception.ProductNotSuppliedException(_receiver.company().id(), productId);
		} catch (UnknownProductInBasketException e) {
			_display.popup(Message.productNotInBasket(productId));
		} catch (SupplyLimitException e) {
			_display.popup(Message.notEnoughInventory(productId));
		}
	}
}
