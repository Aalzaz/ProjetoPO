package erp.core;

class Wrapping extends ServiceDecorator {
	@java.io.Serial
	private static final long serialVersionUID = 202611201800L;

	//Constructor----------------------------------------------------------------------------------

	Wrapping(Shipping shipping) {
		super(shipping);
	}

	//Getters--------------------------------------------------------------------------------------

	@Override
	String name() { return "EMBRULHO"; }

	@Override
	int extraCost() { return 2; }

	@Override
	int extraTime() { return 1; }

	//---------------------------------------------------------------------------------------------

	@Override
	ServiceDecorator wrap(Shipping shipping) { return new Wrapping(shipping); }
}
