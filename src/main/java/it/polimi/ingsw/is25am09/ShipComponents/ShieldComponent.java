package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;
import java.util.concurrent.CancellationException;

public class ShieldComponent extends ShipComponent{
    private Side[] pointing = new Side[2];
    private boolean active;

    public ShieldComponent(Map<Side, Integer> connectorsMap,
                           int x, int y, boolean flipped,
                           ShipBoard ownerShip, Side pointing){
        super(connectorsMap, x, y, flipped, ownerShip);
        this.pointing[0] = pointing;
        if(pointing == Side.NORTH) this.pointing[1] = Side.WEST;
        else if(pointing == Side.WEST) this.pointing[1] = Side.SOUTH;
        else if(pointing == Side.SOUTH) this.pointing[1] = Side.EAST;
        else if(pointing == Side.EAST) this.pointing[1] = Side.NORTH;
        this.active = false;
    }

    //+getPointingArray() : Side[2]
    @Override
    public Side[] getPointingArray(){
        return pointing;
    }

    //+leftRotate() : void
    @Override
    public void leftRotate(){
        super.leftRotate();
        switch (pointing[0]){
            case Side.NORTH -> pointing[0] = Side.WEST;
            case Side.WEST -> pointing[0] = Side.SOUTH;
            case Side.SOUTH -> pointing[0] = Side.EAST;
            case Side.EAST -> pointing[0] = Side.NORTH;
        }
        switch (pointing[1]){
            case Side.NORTH -> pointing[1] = Side.WEST;
            case Side.WEST -> pointing[1] = Side.SOUTH;
            case Side.SOUTH -> pointing[1] = Side.EAST;
            case Side.EAST -> pointing[1] = Side.NORTH;
        }
    }

    //+rightRotate() : void
    @Override
    public void rightRotate(){
        super.rightRotate();
        switch (pointing[0]) {
            case Side.NORTH -> pointing[0] = Side.EAST;
            case Side.EAST -> pointing[0] = Side.SOUTH;
            case Side.SOUTH -> pointing[0] = Side.WEST;
            case Side.WEST -> pointing[0] = Side.NORTH;
        }
        switch (pointing[1]) {
            case Side.NORTH -> pointing[1] = Side.EAST;
            case Side.EAST -> pointing[1] = Side.SOUTH;
            case Side.SOUTH -> pointing[1] = Side.WEST;
            case Side.WEST -> pointing[1] = Side.NORTH;
        }
    }

    //+setPointingArray(sides : Side) : void
    //imposta il lato passato e quello piu vicino in senso antiorario
    @Override
    public void setPointingArray(Side pointing ){
        this.pointing[0] = pointing;
        if(pointing == Side.NORTH) this.pointing[1] = Side.WEST;
        else if(pointing == Side.WEST) this.pointing[1] = Side.SOUTH;
        else if(pointing == Side.SOUTH) this.pointing[1] = Side.EAST;
        else if(pointing == Side.EAST) this.pointing[1] = Side.NORTH;
    }

    //+isSideProtected(side : Side) : bool
    @Override
    public boolean isSideProtected(Side side){
        return pointing[0] == side || pointing[1] == side;
    }

    //+activate(): void
    @Override
    public void activate() throws CancellationException {
        Scanner in = new Scanner(System.in);
        int response=0;
        List<ShipComponent> energysources;
        energysources=ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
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
            else{
                throw new CancellationException();
            }
        }
        else{
            refuse();
            System.out.println("No more batteries!");
        }
    }

    //+refuse(): void
    @Override
    public void refuse(){
        this.active = false;
    }
}
