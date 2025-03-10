package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;
import java.util.stream.*;

public class EngineComponent extends ShipComponent{
    private final boolean isdouble;
    private boolean active;

    public EngineComponent(Map<Side, Integer> connectorsMap,
                           int x, int y, boolean flipped,
                           ShipBoard ownerShip, boolean isdouble){
        super(connectorsMap, x, y, flipped, ownerShip);
        this.isdouble = isdouble;
        this.active = false;
    }

    //+leftRotate() : void        /'Non possono ruotare (ovveride)'/
    @Override
    public void leftRotate(){}

    //+rightRotate() : void       /'Non possono ruotare (ovveride)'/
    @Override
    public void rightRotate(){}

    //+getEnginePower() : int
    @Override
    public int getEnginePower(){
        if(isdouble && !active) return 0;
        return isdouble ? 2 : 1;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return isdouble;
    }

    //+activate(): void
    @Override
    public void activate(){
        Scanner in = new Scanner(System.in);
        int response=0;
        List<EnergyHolderComponent> energysources=null;
        if(isdouble) {
            energysources=ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
                    .filter(x -> ownerShip.isUsable(x[0], x[1]))
                    .map(x -> ownerShip.getComponent(x[0], x[1]))
                    .filter(comp -> comp.getNumOfBatteries()>0)
                    .collect(Collectors.toList());
            if(!energysources.isEmpty()){
                do {
                    System.out.println("Select the EnergyHolder you want to use (0 to exit):");
                    for (int i = 1; i <= energysources.size(); i++) {
                        System.out.println(i + ". EnergyHolder in x=" + energysources.get(i - 1).getCoordinates()[0]
                                + "; y=" + energysources.get(i - 1).getCoordinates()[1]);
                    }
                    try {
                        response= Integer.parseInt(in.nextLine());
                    } catch (Exception e) {System.err.println("Insert an integer!");}
                    if(response<0 || response>energysources.size()+1){
                        System.out.println("Insert a valid integer!");
                    }
                }while(response<0 || response>energysources.size()+1);
                if(response!=0){
                    energysources.get(response-1).useBattery();
                    this.active = true;
                }
            }
            else{
                refuse();
                System.out.println("No more batteries!");
            }
        }
        else{
            System.err.println("The engine is not a double one!");
        }
    }

    //+refuse(): void
    @Override
    public void refuse(){
        if(isdouble){
            this.active=false;
        }
    }

}
