package erp.core;

public enum ProductType {
	NACIONAL(false), 
	IMPORTADO(true);
	private final boolean _needsOrigin;

	//Constructor----------------------------------------------------------------------------------

	ProductType(boolean needsOrigin){
			_needsOrigin = needsOrigin;
	}

	//Getters--------------------------------------------------------------------------------------

	public boolean productNeedsOrigin(){
		return _needsOrigin;
	}
}
