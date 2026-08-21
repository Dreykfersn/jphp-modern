<?php

function terminateProcess(): never
{
    exit(7);
}

terminateProcess();
echo "unreachable\n";
