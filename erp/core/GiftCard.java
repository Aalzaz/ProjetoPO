package erp.core;

class GiftCard extends ServiceDecorator {
	@java.io.Serial
	private static final long serialVersionUID = 202611201800L;

	//Constructor----------------------------------------------------------------------------------

	GiftCard(Shipping shipping) {
		super(shipping);
	}

	//Getters--------------------------------------------------------------------------------------

	@Override
	String name() { return "CARTAO_OFERTA"; }

	@Override
	int extraCost() { return 1; }

	@Override
	int extraTime() { return 0; }

	//---------------------------------------------------------------------------------------------

	@Override
	ServiceDecorator wrap(Shipping shipping) { return new GiftCard(shipping); }
}
