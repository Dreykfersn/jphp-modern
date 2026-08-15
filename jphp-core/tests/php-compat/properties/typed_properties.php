<?php

declare(strict_types=1);

class TypedBox {
    public int|string $value;
    public ?string $maybe;
    public int $count = 1;
}

$box = new TypedBox();
$value = new ReflectionProperty(TypedBox::class, 'value');
$maybe = new ReflectionProperty(TypedBox::class, 'maybe');

echo ($value->hasType() ? 'typed' : 'untyped'), ':', get_class($value->getType()), ':', (string) $value->getType(), "\n";
echo ($value->isInitialized($box) ? 'initialized' : 'uninitialized'), "\n";

try {
    $unused = $box->value;
} catch (Error $error) {
    echo get_class($error), "\n";
}

$box->value = 42;
echo $box->value, ':', ($value->isInitialized($box) ? 'initialized' : 'uninitialized'), "\n";
$box->value = 'forty-two';
echo $box->value, "\n";

try {
    $box->value = [];
} catch (TypeError $error) {
    echo get_class($error), "\n";
}

echo ($maybe->isInitialized($box) ? 'initialized' : 'uninitialized'), "\n";
$box->maybe = null;
echo ($box->maybe === null ? 'null' : 'not-null'), ':', ($maybe->isInitialized($box) ? 'initialized' : 'uninitialized'), "\n";
echo $box->count, "\n";
