package erp.core;

class TransportModality implements Shipping {
	@java.io.Serial
	private static final long serialVersionUID = 202608261201L;
	private final String _name;
	private final int _cost;
	private final int _time;

	//Constructor----------------------------------------------------------------------------------

	TransportModality(String name, int cost, int time) {
		_name = name;
		_cost = cost;
		_time = time;
	}

	//Getters--------------------------------------------------------------------------------------

	@Override
	public int cost() { return _cost; }

	@Override
	public int time() { return _time; }

	@Override
	public String description() { return _name; }
}
