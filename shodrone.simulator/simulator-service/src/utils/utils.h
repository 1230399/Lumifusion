#ifndef UTILS_H
#define UTILS_H

#include <stdio.h>
#include <time.h>

#define LOGFILE "collision_log.log"

void writeInLog(char* s);
void flushFile();

#endif