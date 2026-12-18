package erp.core;

abstract class ServiceDecorator implements Shipping {
	@java.io.Serial
	private static final long serialVersionUID = 202611201800L;
	private final Shipping _shipping;

	//Constructor----------------------------------------------------------------------------------

	ServiceDecorator(Shipping shipping) {
		_shipping = shipping;
	}

	//Getters--------------------------------------------------------------------------------------

	abstract String name();

	abstract int extraCost();

	abstract int extraTime();

	//---------------------------------------------------------------------------------------------

	abstract ServiceDecorator wrap(Shipping shipping);

	@Override
	public int cost() { return _shipping.cost() + extraCost(); }

	@Override
	public int time() { return _shipping.time() + extraTime(); }

	@Override
	public String description() { return _shipping.description() + "+" + name(); }
}
