package erp.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import erp.core.exception.InvalidBasketInPurchaseException;
import erp.core.exception.SupplyLimitException;

public class Purchase implements Serializable {
	@java.io.Serial
	private static final long serialVersionUID = 202611201800L;
	private final Client 						_client;
	private final Company 						_company;
	private final int 							_date;
	private final int 							_id;
	private final Map<Integer, PurchaseLine> 	_lines = new TreeMap<>();
	private final List<Order> 					_orders = new ArrayList<>();

	//Constructor----------------------------------------------------------------------------------

	public Purchase(int id, Basket basket, int date) throws SupplyLimitException, InvalidBasketInPurchaseException {
		if(!basket.canCheckout())
			throw new InvalidBasketInPurchaseException(basket.company().id(), basket.client().email());
		_id      = id;
		_date    = date;
		_client  = basket.client();
		_company = basket.company();

		for (BasketItem item : basket.items()) {
			Product prd = item.product();
			SuppliedProduct supply = prd.suplyInCompany(_company);
			if (supply.units() < item.quantity())
				throw new SupplyLimitException(_company.id(), prd.id());
			_lines.put(prd.id(), new PurchaseLine(prd, item.quantity(), supply.price()));
		}

		for (List<PurchaseLine> group : basket.splitStrategy().split(_lines.values())) {
			Order order = new Order(_id, _date, group, basket.newShipping());
			order.addObserver(_client);
			_orders.add(order);
		}
		Collections.sort(_orders);
	}

	//Getters--------------------------------------------------------------------------------------

	public int id(){ return _id; }

	public int date(){ return  _date; }

	public Client client(){ return _client; }

	public Company company(){ return _company; }

	public Collection<Order> orders(){ return Collections.unmodifiableList(_orders); }


	public double itemsPrice(){
		double total = 0;
		for (PurchaseLine line : _lines.values())
			total += line.totalPrice();
		return total;
	}

	public double ordersCost(){
		double total = 0;
		for (Order order : _orders)
			total += order.cost();
		return total;
	}

	public double totalCost(){ return itemsPrice() + ordersCost(); }

	//---------------------------------------------------------------------------------------------

	void dateChanged(int date){
		for (Order order : _orders)
			order.dateChanged(date);
	}

	public String details(){
		String text = toString();
		for (Order order : _orders)
			text += "\n" + order.details();
		return text;
	}

	@Override
	public String toString(){
		return String.format(Locale.US, "%d - %s - %d - %d - %.2f - %.2f - %.2f", _id, _client.email(), _company.id(),
				_date, itemsPrice(), ordersCost(), totalCost());
	}
}
