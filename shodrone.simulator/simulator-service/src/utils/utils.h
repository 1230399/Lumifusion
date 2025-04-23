#ifndef UTILS_H
#define UTILS_H

#include <stdio.h>
#include <time.h>

#define LOGFILE "collision_log.txt"

void writeInLog(char* s);
void flushFile();

#endif