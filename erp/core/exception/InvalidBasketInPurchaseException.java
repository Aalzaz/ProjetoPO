package erp.core.exception;

public class InvalidBasketInPurchaseException extends Exception{
	@java.io.Serial
	private static final long serialVersionUID = 202611211400L;
	private final int 		_companyId;
	private final String 	_email;

	public InvalidBasketInPurchaseException(int id, String email){
		_companyId = id;
		_email = email;
	}

	public int companyId(){ return _companyId; }

	public String clientEmail(){ return _email; }

	@Override
	public String getMessage() {
		return "O cabaz de " + _email + " na empresa " + _companyId + " não pode ser finalizado.";
	}
}
