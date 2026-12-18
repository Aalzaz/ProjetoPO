package erp.core;

import java.io.Serializable;

interface Shipping extends Serializable {
	int cost();
	int time();
	String description();
}
