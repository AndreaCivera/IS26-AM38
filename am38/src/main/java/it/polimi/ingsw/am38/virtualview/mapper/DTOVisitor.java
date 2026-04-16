package it.polimi.ingsw.am38.virtualview.mapper;

import it.polimi.ingsw.am38.exceptions.NoValidResultException;

public class DTOVisitor {
    private Object result;

    public DTOVisitor() {
    }

    public Object getResult() {
        if (result != null) {
            return result;
        }
        else throw new NoValidResultException("Result is null");
    }

    public void setResult(Object result) {
        this.result = result;
    }
}
