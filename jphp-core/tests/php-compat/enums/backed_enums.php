<?php

enum TextCode: string
{
    case One = '1';
    case Ready = 'ready';
}

enum NumberCode: int
{
    case Two = 2;
    case Seven = 7;
}

echo TextCode::Ready->name, ':', TextCode::Ready->value, "\n";
echo TextCode::from('1') === TextCode::One ? "exact\n" : "different\n";
echo TextCode::from(1) === TextCode::One ? "weak-int\n" : "different\n";
echo NumberCode::from('2') === NumberCode::Two ? "weak-string\n" : "different\n";
echo TextCode::tryFrom('absent') === null ? "null\n" : "found\n";
echo NumberCode::Seven instanceof BackedEnum ? "backed\n" : "not-backed\n";

try {
    NumberCode::from(99);
} catch (ValueError $error) {
    echo "value-error\n";
}
