package erp.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

class Order implements Serializable, Comparable<Order> {
	@java.io.Serial
	private static final long serialVersionUID = 202612181200L;
	private static final int PROCESSING_COST = 5;
	private static final int FREE_PROCESSING_LIMIT = 50;
	private final int _purchaseId;
	private final int _deliveryDate;
	private final List<PurchaseLine> _lines;
	private final Shipping _shipping;
	private final List<OrderObserver> _observers = new ArrayList<>();
	private boolean _delivered;

	//Constructor----------------------------------------------------------------------------------

	Order(int purchaseId, int purchaseDate, List<PurchaseLine> lines, Shipping shipping) {
		_purchaseId = purchaseId;
		_lines = new ArrayList<>(lines);
		_shipping = shipping;
		_deliveryDate = purchaseDate + baseDeadline() + shipping.time();
	}

	//Getters--------------------------------------------------------------------------------------

	int deliveryDate() { return _deliveryDate; }

	int cost() { return processingCost() + _shipping.cost(); }

	//---------------------------------------------------------------------------------------------

	void addObserver(OrderObserver observer) { _observers.add(observer); }

	void dateChanged(int date) {
		if (date == _deliveryDate - 1)
			notifyObservers("ENTREGA_AMANHA");
		if (!_delivered && date >= _deliveryDate) {
			_delivered = true;
			notifyObservers("ENTREGUE");
		}
	}

	private void notifyObservers(String subject) {
		Notification notification = new Notification(subject, toString());
		for (OrderObserver observer : _observers)
			observer.update(notification);
	}

	String details() {
		String text = header();
		for (PurchaseLine line : _lines)
			text += "\n" + line;
		return text;
	}

	private int firstProductId() { return _lines.get(0).product().id(); }

	private int baseDeadline() {
		int deadline = 0;
		for (PurchaseLine line : _lines)
			deadline = Math.max(deadline, line.product().baseDeliveryTime());
		return deadline;
	}

	private int processingCost() {
		double value = 0;
		for (PurchaseLine line : _lines)
			value += line.totalPrice();
		if (value > FREE_PROCESSING_LIMIT)
			return 0;
		return PROCESSING_COST;
	}

	private String header() {
		return String.format(Locale.US, "%d - %s - %d - %.2f",
				_purchaseId, _shipping.description(), _deliveryDate, (double) cost());
	}

	@Override
	public int compareTo(Order other) {
		int result = Integer.compare(_deliveryDate, other._deliveryDate);
		if (result == 0)
			result = Integer.compare(firstProductId(), other.firstProductId());
		return result;
	}

	@Override
	public String toString() {
		List<String> ids = new ArrayList<>();
		for (PurchaseLine line : _lines)
			ids.add(String.valueOf(line.product().id()));
		return header() + " - " + String.join(", ", ids);
	}
}
