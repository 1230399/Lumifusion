#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include "micro-services.h"
#include "utils/utils.h"

#define BUFFER_SIZE 256

int main(int argc, char *argv[])
{
    flushFile();

    if (argc < 2)
    {
        printf("\033[1;31mERROR: provide the threshold as a command line argument!\033[0m");
        return 1;
    }

    int treshold = atoi(argv[1]);

    if (treshold <= 0)
    {
        printf("\033[1;31mERROR: the threshold must be a positive integer!\033[0m");
        return 1;
    }
    
    int allData = 0;
    int maxTimesteps = -1;
    int gridSize = -1;
    int droneNumber = -1;
    
	while(!allData){
		droneNumber = get_num_drones_from_csv();
		if (droneNumber <= 0)
		{
			printf("\033[1;31mERROR: the CSV file is empty or invalid!\033[0m");
			return 1;
		}
		
		gridSize = get_max_coordinate_from_csv();
		if (gridSize <= 0)
		{
			printf("\033[1;31mERROR: the CSV file is empty or invalid!\033[0m");
			return 1;
		}
		
		maxTimesteps = get_max_timesteps_from_csv();
		if (maxTimesteps <= 0)
		{
			printf("\033[1;31mERROR: the CSV file is empty or invalid!\033[0m");
			return 1;
		}
		
		if(droneNumber > 0 && gridSize > 0 && maxTimesteps > 0){
			allData = 1;
		}

        //printf("%d, %d, %d", maxTimesteps, gridSize, droneNumber);
	}

    printf("Waiting for Show data from server.\n");

    char referencia[BUFFER_SIZE];
    char showid[BUFFER_SIZE];
    int try = 0;

    while (!try)
    {
        // 1. Espera até receber referência e ShowID pelo socket (bloqueante)
        if (receive_showid_from_socket(referencia, sizeof(referencia), showid, sizeof(showid)))
        {
            printf("\033[1;31mERROR: No proposals available or connection failed. Retrying in 5 seconds...\033[0m\n");
            sleep(5); // Wait 5 seconds before retrying
            continue; // Volta a escutar
        }

        printf("Received show data, iniciating simulation (%s)\n", referencia);
        //printf("Received: %s %s\n", referencia, showid);
        try = 1;
    }
    // 2. Executa simulação com a referência recebida
    int simulation_result = initializeSimulation(referencia, droneNumber, gridSize, treshold, maxTimesteps);

    // 3. Envia resultado (1=sucesso, 0=insucesso) + ShowID de volta ao servidor
    if (send_result_to_server(simulation_result == 0 ? 1 : 0, showid))
    {
        printf("\033[1;31mERROR: failed to send result to server\033[0m");
    }

    return 0;
}
