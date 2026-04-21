package it.polimi.ingsw.am38.virtualview.DTO;

import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;

public interface IDTOObject<T> {
    T toDTO(DTOVisitor visitor);
}
