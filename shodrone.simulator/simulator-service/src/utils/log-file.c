#include <stdio.h>
#include <time.h>
#include <unistd.h>
#include "utils.h"

//#define LOGFILE "collision_log.txt"

FILE *collision_log;

void writeInLog(char* s) {	
    if (collision_log == NULL) {
        collision_log = fopen(LOGFILE, "a");
        if (collision_log == NULL) {
            fprintf(stderr, "Error opening log file.\n");
            return;
        }
    }
    
    time_t now = time(NULL);
    char timestamp[64];
    strftime(timestamp, sizeof(timestamp), "[%d/%m/%Y %H:%M:%S] ", localtime(&now));
    
    fprintf(collision_log, "%s%s\n", timestamp, s);
    
    fflush(collision_log);
}

void flushFile() {
    if (access(LOGFILE, F_OK) == 0 && remove(LOGFILE) != 0) {
        fprintf(stderr, "Error in the LOG file. %s.\n", LOGFILE);
    }
}