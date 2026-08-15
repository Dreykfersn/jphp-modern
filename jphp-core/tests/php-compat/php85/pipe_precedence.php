<?php

$double = function ($value) {
    return $value * 2;
};

$result = 5 + 2 |> $double;
echo $result, "\n";
echo ($result == 14 ? "comparison\n" : "wrong\n");
