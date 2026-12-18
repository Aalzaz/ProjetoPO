package erp.core;

import java.io.Serializable;
import java.util.Locale;

public class BasketItem implements Serializable {
	@java.io.Serial
	private static final long serialVersionUID = 202608261200L;
	private  int 		_quant;
	private  Product 	_prd;

	//Constructor----------------------------------------------------------------------------------

	public BasketItem(int quant, Product prd){
		_quant 	= quant;
		_prd 	= prd;
	}

	//Getters--------------------------------------------------------------------------------------

	public int quantity(){ return _quant; }

	public double unitPrice(Company cmp ){ return _prd.suplyInCompany(cmp).price(); }

	public double totalPrice(Company cmp ){ return  unitPrice(cmp) * _quant; }

	public Product product(){ return _prd; }

	//---------------------------------------------------------------------------------------------

	void update(int delta){
		_quant += delta;
	}

	String line(Company cmp){
		return String.format(Locale.US, "  %d - %s - %d - %.2f - %.2f", _prd.id(), _prd.name(), _quant, unitPrice(cmp), totalPrice(cmp));
	}

}
