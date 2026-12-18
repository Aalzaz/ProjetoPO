package erp.core;

import java.io.Serializable;
import java.util.Locale;

class PurchaseLine implements Serializable{
	@java.io.Serial
	private static final long serialVersionUID = 202611201800L;
	private final Product 	_product;
	private final int 		_quantity;
	private final double 	_unitPrice;

	//Constructor----------------------------------------------------------------------------------
	public PurchaseLine(Product prd, int quant, double unitPrice){
		_product = 		prd;
		_quantity = 	quant;
		_unitPrice = 	unitPrice;
	}
	//Getter---------------------------------------------------------------------------------------
	
	public Product product(){ return _product; }

	public int quantity(){ return _quantity; }

	public double unitPrice(){ return  _unitPrice; }

	public double totalPrice(){ return _quantity * _unitPrice; }

	//---------------------------------------------------------------------------------------------
	@Override 
	public String toString(){
		return String.format(Locale.US, "  %d - %s - %d - %.2f - %.2f", _product.id(), _product.name(), _quantity, _unitPrice, totalPrice());
	}
}
