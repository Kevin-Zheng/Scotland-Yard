package uk.ac.bris.cs.scotlandyard.ui.ai;

import com.google.common.collect.ImmutableSet;
import uk.ac.bris.cs.scotlandyard.model.Board;
import uk.ac.bris.cs.scotlandyard.model.GameSetup;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard;

import java.util.*;

public class BFS {
    //Largest possible int that could be stored in Java.
    private static final int MAX =  Integer.MAX_VALUE;
    public static int[] FindDistance(Board board, int source){

        //Initialisation of the variables
        GameSetup setup = board.getSetup();
        int u = 0;

        /*
        We initialize the length of shortest distance to source array to be the number of the nodes plus 1 to
        accommodate direct indexing using location
         */
        int[] dist = new int[setup.graph.nodes().size() + 1];

        //Initialization the distance of every node but source to be infinity
        Arrays.fill(dist, MAX);
        dist[source] = 0;

        //We use a queue for FIFO
        Queue<Integer> q = new ArrayDeque<>();
        //Initialize the queue with source
        q.add(source);

        while(!q.isEmpty()){
            //access the node with the shortest distance by dequeuing the element at the front of the queue.
            u = q.remove();
            for(int v : setup.graph.adjacentNodes(u)){
                //Detectives can't use the ferry so we shouldn't consider edges that utilise ferry
                if(!setup.graph.edgeValueOrDefault(u,v, ImmutableSet.of()).contains(ScotlandYard.Transport.FERRY)){
                    //It takes one ticket to travel to the adjacent node and therefore the weight is always 1
                    int alt = dist[u] + 1;
                    if(alt < dist[v]){
                        /*if the current shortest distance is smaller than the previous shortest distance
                        then update it with the former */
                        dist[v] = alt;
                        //add the adjacent nodes of a particular node to the end of the queue
                        q.add(v);
                    }
                }

            }
        }
        //return an int array with the shortest distance of every node on the graph to the source location  
        return dist;
    }

}
