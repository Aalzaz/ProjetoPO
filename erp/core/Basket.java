package erp.core;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

import erp.core.exception.InvalidBasketInPurchaseException;
import erp.core.exception.ProductNotSuppliedException;
import erp.core.exception.SupplyLimitException;
import erp.core.exception.UnknownProductInBasketException;

public class Basket implements Serializable {
	@java.io.Serial
	private static final long serialVersionUID = 202608261200L;
	private Company                   	_company;
	private Map<Integer, BasketItem> 	_items    = new TreeMap<>();
	private List<ServiceDecorator>	_services = new ArrayList<>();
	private TransportModality			_modality;
	private SplitStrategy				_splitStrategy = new SingleOrderSplit();
	private Client                    	_client;

	//Constructor----------------------------------------------------------------------------------

	public Basket(Client client, Company cmp){
	_company = cmp;
	_client  = client;
	}

	//Getters--------------------------------------------------------------------------------------

	public Company company(){ return _company; }

	public Client client(){ return _client; }

	public boolean hasModality(){ return _modality != null; }

	Collection<BasketItem> items(){ return _items.values(); }

	//---------------------------------------------------------------------------------------------

	void addService(ServiceDecorator service) { _services.add(service); }

	void setModality(TransportModality modality) { _modality = modality; }

	SplitStrategy splitStrategy() { return _splitStrategy; }

	void setSplitStrategy(SplitStrategy strategy) { _splitStrategy = strategy; }

	Shipping newShipping() {
		Shipping shipping = _modality;
		if (shipping == null)
			shipping = new TransportModality("SEM TRANSPORTE", 0, 0);
		for (int i = _services.size() - 1; i >= 0; i--)
			shipping = _services.get(i).wrap(shipping);
		return shipping;
	}

	Purchase checkout(int currDate, int purchaseId) throws SupplyLimitException, InvalidBasketInPurchaseException{
		Purchase p = new Purchase(purchaseId, this, currDate);
		for (BasketItem item : _items.values()) {
			SuppliedProduct supply = item.product().suplyInCompany(_company);
			supply.update(supply.factor(), supply.units() - item.quantity());
		}
		_client.debit(p.totalCost());
		_company.addPurchase(p);
		_items.clear();
		_services.clear();
		_modality = null;
		_splitStrategy = new SingleOrderSplit();
		return p;
	}

	int update(Product prd, int delta) throws ProductNotSuppliedException, SupplyLimitException,
										UnknownProductInBasketException {
	BasketItem item = _items.get(prd.id());
	if (item == null) {
		int units = _company.supply(prd).units();    
		if (delta <= 0)
			throw new UnknownProductInBasketException(prd.id());
		if (delta > units)
			throw new SupplyLimitException(_company.id(), prd.id());
		_items.put(prd.id(), new BasketItem(delta, prd));
		return delta;
	}
	int total = item.quantity() + delta;
	if (total <= 0) {                                 
		_items.remove(prd.id());
		return 0;
	}
	if (total > _company.supply(prd).units())
		throw new SupplyLimitException(_company.id(), prd.id());
	item.update(delta);
	return total;
}

	public boolean canCheckout(){
		return !_items.isEmpty() && hasModality();
	}
	
	@Override
	public String toString(){
		double total = 0;
		String lines = "";
		for (BasketItem item : _items.values()) {
			total += item.totalPrice(_company);
			lines += "\n" + item.line(_company);
		}
		return String.format(Locale.US, "%s - %d - %s - %s - %.2f", _client.email(), _company.id(),
				_splitStrategy.name(), newShipping().description(), total) + lines;
	}

	
}
