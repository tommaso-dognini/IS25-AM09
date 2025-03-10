package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class CannonComponent extends ShipComponent {
    private final boolean isdouble;
    private Side pointing;
    private boolean active;

    public CannonComponent(Map<Side, Integer> connectorsMap,
                           int x, int y, boolean flipped,
                           ShipBoard ownerShip, boolean isdouble, Side pointing){
        super(connectorsMap, x, y, flipped, ownerShip);
        this.isdouble = isdouble;
        this.pointing = pointing;
        this.active = false;
    }

    //+leftRotate() : void
    @Override
    public void leftRotate(){
        super.leftRotate();
        switch (pointing){
            case Side.NORTH -> pointing = Side.WEST;
            case Side.WEST -> pointing = Side.SOUTH;
            case Side.SOUTH -> pointing = Side.EAST;
            case Side.EAST -> pointing = Side.NORTH;
        }
    }

    //+rightRotate() : void
    @Override
    public void rightRotate(){
        super.rightRotate();
        switch (pointing) {
            case Side.NORTH -> pointing = Side.EAST;
            case Side.EAST -> pointing = Side.SOUTH;
            case Side.SOUTH -> pointing = Side.WEST;
            case Side.WEST -> pointing = Side.NORTH;
        }
    }

    //+getFirePower() : int
    @Override
    public double getFirePower(){
        double power;
        if(pointing==Side.NORTH) power=1;
        else power=0.5;
        if(isdouble && !active) return 0;
        return isdouble ? power*2 : power;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return isdouble;
    }

    //+getPointing() : Side
    @Override
    public Side getPointing(){
        return pointing;
    }

    //+setPointing(side : Side) : CannonComponent
    @Override
    public void setPointing(Side pointing){
        this.pointing = pointing;
    }

    //+activate(): void
    @Override
    public void activate(){
        Scanner in = new Scanner(System.in);
        int response=0;
        List<ShipComponent> energysources;
        if(isdouble) {
            energysources=
                    ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
                    .filter(x -> ownerShip.isUsableCoordinates(x[0], x[1]))
                    .map(x -> ownerShip.getComponent(x[0], x[1]))
                    .filter(comp -> comp.getNumOfBatteries()>0)
                    .toList();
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
            System.err.println("The Cannon is not a double one!");
        }
    }

    //+refuse(): void
    @Override
    public void refuse(){
        if(isdouble) {
            this.active = false;
        }
    }

}
