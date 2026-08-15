<?php

declare(strict_types=1);

function selected(string $name): string {
    echo "selected:$name\n";
    return $name;
}

echo match ('1') {
    1 => 'loose',
    '1' => 'strict',
}, "\n";

echo match (2) {
    1, 2 => 'multiple',
    default => 'default',
}, "\n";

$lazy = match (2) {
    1 => selected('wrong'),
    2 => selected('right'),
    default => selected('also-wrong'),
};
echo $lazy, "\n";

echo 'nested:', match (1) {
    1 => match ('b') {
        'a' => 'A',
        'b' => 'B',
    },
}, ':suffix', "\n";

try {
    match ('none') {
        'some' => 'value',
    };
} catch (UnhandledMatchError $error) {
    echo get_class($error), "\n";
}
