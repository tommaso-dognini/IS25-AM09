package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;

import java.util.*;

public class DoubleCannonComponent extends CannonComponent{

    public DoubleCannonComponent(Map<Side, Integer> connectorsMap, int x, int y, boolean flipped, ShipBoard ownerShip, Side pointing) {
        super(connectorsMap, x, y, flipped, ownerShip, pointing);
    }

    //+activate(): void
    @Override
    public void activate() throws Exception {
        Scanner in = new Scanner(System.in);
        int response=0;
        List<ShipComponent> energysources;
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
            else{
                throw new Exception();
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

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return true;
    }
}
