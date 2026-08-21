<?php

class ImmutableName
{
    public function __construct(public readonly string $name)
    {
    }
}

#[Attribute(Attribute::TARGET_PROPERTY)]
class ReadonlyMarker
{
}

class LazyReadonly
{
    #[ReadonlyMarker]
    public readonly int $value;

    public function initialize(int $value): void
    {
        $this->value = $value;
    }
}

$value = new ImmutableName('Ada');
$property = new ReflectionProperty(ImmutableName::class, 'name');
echo $value->name, "\n";
echo $property->isReadOnly() ? "readonly\n" : "mutable\n";
echo ($property->getModifiers() & ReflectionProperty::IS_READONLY) !== 0 ? "modifier\n" : "missing\n";
echo $property->isInitialized($value) ? "initialized\n" : "uninitialized\n";

try {
    $value->name = 'Grace';
} catch (Error $error) {
    echo "reassign-error\n";
}

try {
    unset($value->name);
} catch (Error $error) {
    echo "unset-error\n";
}

try {
    $reference =& $value->name;
} catch (Error $error) {
    echo "reference-error\n";
}

$lazy = new LazyReadonly();
$lazyProperty = new ReflectionProperty(LazyReadonly::class, 'value');
echo $lazyProperty->isInitialized($lazy) ? "initialized\n" : "lazy-uninitialized\n";
$lazy->initialize(12);
echo $lazy->value, ':', $lazyProperty->isInitialized($lazy) ? 'initialized' : 'uninitialized', "\n";
try {
    $lazy->initialize(13);
} catch (Error $error) {
    echo "single-init-error\n";
}
echo count($lazyProperty->getAttributes(ReadonlyMarker::class)), "\n";
