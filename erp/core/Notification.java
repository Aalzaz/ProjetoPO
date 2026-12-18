package erp.core;

import java.io.Serializable;

public class Notification implements Serializable {
	@java.io.Serial
	private static final long serialVersionUID = 202612181200L;
	private final String _subject;
	private final String _description;

	//Constructor----------------------------------------------------------------------------------

	Notification(String subject, String description) {
		_subject = subject;
		_description = description;
	}

	//---------------------------------------------------------------------------------------------

	@Override
	public String toString() { return _subject + ": " + _description; }
}
