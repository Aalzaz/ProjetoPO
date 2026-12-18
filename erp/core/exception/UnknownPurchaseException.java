package erp.core.exception;

public class UnknownPurchaseException extends Exception {
	@java.io.Serial
	private static final long serialVersionUID = 202612181200L;
	private final int _id;

	public UnknownPurchaseException(int id) {
		_id = id;
	}

	@Override
	public String getMessage() {
		return "Compra com o id: " + _id + " não existe no sistema.";
	}
}
