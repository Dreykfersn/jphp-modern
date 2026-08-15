<?php

function nullable_value(?string $value): ?string {
    return $value;
}

echo nullable_value(null) === null ? "null\n" : "unexpected\n";
echo nullable_value('jphp'), "\n";
