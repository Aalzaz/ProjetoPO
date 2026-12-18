package erp.core;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import erp.core.exception.InvalidClientException;


public class Client implements OrderObserver, Comparable<Client> {
	@java.io.Serial
	private static final long serialVersionUID = 202616112100L;
	private String                  _email;
	private String                  _name;
	private double                  _totalSpent;
	private Map<Integer, Basket>    _baskets;
	private final Inbox             _inbox = new Inbox();
	private NotificationMechanism   _mechanism = _inbox;

	//Constructor----------------------------------------------------------------------------------

	public Client(String email, String name) throws InvalidClientException{
		verify(name, email);
		_name    = name;
		_email   = email;
		_baskets = new HashMap<>();
	}

	//Getters--------------------------------------------------------------------------------------

	public Basket basketInCompany(Company cmp) {
		if (!_baskets.containsKey(cmp.id())){
			Basket newbBasket = new Basket(this, cmp);
			_baskets.put(cmp.id(), newbBasket);
		}
		return _baskets.get(cmp.id());
	}

	public String name(){ return _name; }

	public String email(){ return _email; }

	public double totalSpent(){ return _totalSpent; }

	//---------------------------------------------------------------------------------------------

	private void verify(String name, String email) throws InvalidClientException{
		stringVerifier(name);
		stringVerifier(email);
	}

	private void stringVerifier(String name) throws InvalidClientException{
		if(name == null || name.length() == 0)
			throw new InvalidClientException("NOME", "Não dever ser vazio/nulo");
	}

	void setNotificationMechanism(NotificationMechanism mechanism){ _mechanism = mechanism; }

	List<Notification> takeNotifications(){ return _inbox.takeAll(); }

	@Override
	public void update(Notification notification){ _mechanism.send(notification); }

	void debit(double val){
		_totalSpent += val;
	}

	@Override
	public int compareTo(Client other){
		int result = _name.compareToIgnoreCase(other._name);
		if (result == 0)
			result = _email.compareToIgnoreCase(other._email);
		return result;
	}

	@Override 
	public String toString(){
		return String.format(Locale.US, "%s - %s - %.2f", _email, _name, _totalSpent);
	}
	
}
