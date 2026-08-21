<?php

declare(strict_types=1);

enum StrictCode: string
{
    case One = '1';
}

echo StrictCode::from('1')->name, "\n";
try {
    StrictCode::from(1);
} catch (TypeError $error) {
    echo "strict-type-error\n";
}

try {
    StrictCode::tryFrom(1);
} catch (TypeError $error) {
    echo "strict-try-type-error\n";
}
