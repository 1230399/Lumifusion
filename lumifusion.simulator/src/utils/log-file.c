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
        
    fprintf(collision_log, "%s\n", s);
    
    fflush(collision_log);
}

void flushFile() {
    if (access(LOGFILE, F_OK) == 0 && remove(LOGFILE) != 0) {
        fprintf(stderr, "Error in the LOG file. %s.\n", LOGFILE);
    }
}
