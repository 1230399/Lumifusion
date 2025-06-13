#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "micro-services.h"
#include "utils/socket.c"

int main(int argc, char *argv[]) {
    flushFile();

    if (argc < 3) {
        writeInLog("ERROR: provide the CSV file and the threshold as arguments!");
        return 1;
    }

    char *csvFile = argv[1];
    int treshold = atoi(argv[2]);

    if (treshold <= 0) {
        writeInLog("ERROR: the threshold must be a positive integer!");
        return 1;
    }

    int droneNumber = get_num_drones_from_csv(csvFile);
    if (droneNumber <= 0) {
        writeInLog("ERROR: the CSV file is empty or invalid!");
        return 1;
    }
    int gridSize = get_max_coordinate_from_csv(csvFile);
    if (gridSize <= 0) {
        writeInLog("ERROR: the CSV file is empty or invalid!");
        return 1;
    }
    int maxTimesteps = get_max_timesteps_from_csv(csvFile);
    if (maxTimesteps <= 0) {
        writeInLog("ERROR: the CSV file is empty or invalid!");
        return 1;
    }

    printf("Waiting for Show data from server.\n");

    while (1) {
        flushFile(); // Limpa log a cada ciclo, opcional

        char referencia[BUFFER_SIZE];
        char showid[BUFFER_SIZE];

        // 1. Espera até receber referência e ShowID pelo socket (bloqueante)
        if (receive_showid_from_socket(referencia, sizeof(referencia), showid, sizeof(showid))) {
            //writeInLog("ERROR: failed to receive reference and ShowID from socket");
            continue; // Volta a escutar
        }

        // 2. Executa simulação com a referência recebida
        int simulation_result = initializeSimulation(referencia, droneNumber, gridSize, treshold, maxTimesteps);

        // 3. Envia resultado (1=sucesso, 0=insucesso) + ShowID de volta ao servidor
        if (send_result_to_server(simulation_result == 0 ? 1 : 0, showid)) {
            //writeInLog("ERROR: failed to send result to server");
            continue;
        }

        writeInLog("INFO: Simulation processed and result sent. Waiting for next ShowID...");
    }

    return 0;
}
