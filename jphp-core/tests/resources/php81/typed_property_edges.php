--TEST--
Typed static properties and reflection initialization.
--FILE--
<?php

class StaticBox {
    public static int $count = 1;
}

echo StaticBox::$count, "\n";
StaticBox::$count += 2;
echo StaticBox::$count, "\n";
try {
    StaticBox::$count = [];
} catch (TypeError $e) {
    echo "static-type-error\n";
}
$staticAlias =& StaticBox::$count;
$staticAlias = 7;
echo StaticBox::$count, "\n";
try {
    $staticAlias = [];
} catch (TypeError $e) {
    echo "static-reference-type-error\n";
}

class LateInit {
    public int $value;
}

$object = new LateInit();
$property = new ReflectionProperty(LateInit::class, 'value');
var_dump($property->isInitialized($object));
$property->setValue($object, 9);
echo $object->value, ':', ($property->isInitialized($object) ? 'initialized' : 'uninitialized'), "\n";
try {
    $property->setValue($object, []);
} catch (TypeError $e) {
    echo "reflection-type-error\n";
}
unset($object->value);
var_dump($property->isInitialized($object));
try {
    $unused = $object->value;
} catch (Error $e) {
    echo "unset-read-error\n";
}

class StaticLateValue {
    public static int $value;
}

$staticProperty = new ReflectionProperty(StaticLateValue::class, 'value');
var_dump($staticProperty->isInitialized());
try {
    $unused = StaticLateValue::$value;
} catch (Error $e) {
    echo "static-read-error\n";
}
$staticProperty->setValue(null, 6);
echo StaticLateValue::$value, ':', ($staticProperty->isInitialized() ? 'initialized' : 'uninitialized'), "\n";

class ReferencedValue {
    public int $value = 4;
}

$referenced = new ReferencedValue();
$alias =& $referenced->value;
$alias = 5;
echo $referenced->value, "\n";
try {
    $alias = [];
} catch (TypeError $e) {
    echo "reference-type-error\n";
}
echo $referenced->value, "\n";

class NullableReference {
    public ?int $value;
}

$nullable = new NullableReference();
$nullableAlias =& $nullable->value;
echo $nullable->value === null ? "reference-null\n" : "reference-other\n";

?>
--EXPECT--
1
3
static-type-error
7
static-reference-type-error
bool(false)
9:initialized
reflection-type-error
bool(false)
unset-read-error
bool(false)
static-read-error
6:initialized
5
reference-type-error
5
reference-null
