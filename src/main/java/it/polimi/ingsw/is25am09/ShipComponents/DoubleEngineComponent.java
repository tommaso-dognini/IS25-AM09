package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public final class DoubleEngineComponent extends EngineComponent{

    public DoubleEngineComponent(Map<Side, Integer> connectorsMap, boolean flipped) {
        super(connectorsMap, flipped);
    }

    @Override
    public void activate(){
        try {
            super.activate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.active = true;
    }

    //+refuse(): void
    @Override
    public void refuse(){
        this.active=false;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return true;
    }
}
