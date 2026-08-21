--TEST--
PHP 8.1 never and static return types.
--FILE--
<?php

function stopNow(): never {
    throw new Exception('stop');
}

function fallsThrough(): never {
}

try {
    stopNow();
} catch (Exception $e) {
    echo "never-throw\n";
}

try {
    fallsThrough();
} catch (TypeError $e) {
    echo "never-fallthrough-error\n";
}

class Factory {
    public static function make(): static {
        return new static();
    }

    public static function wrong(): static {
        return new Factory();
    }
}

class ChildFactory extends Factory {
}

class OverrideFactory extends Factory {
    public static function make(): static {
        return parent::make();
    }
}

var_dump(Factory::make() instanceof Factory);
var_dump(ChildFactory::make() instanceof ChildFactory);
var_dump(OverrideFactory::make() instanceof OverrideFactory);
try {
    ChildFactory::wrong();
} catch (TypeError $e) {
    echo "static-return-error\n";
}

$never = new ReflectionFunction('stopNow');
echo $never->getReturnType()->getName(), "\n";
var_dump($never->getReturnType()->isBuiltin());
$static = new ReflectionMethod(Factory::class, 'make');
echo $static->getReturnType()->getName(), "\n";
var_dump($static->getReturnType()->isBuiltin());

?>
--EXPECT--
never-throw
never-fallthrough-error
bool(true)
bool(true)
bool(true)
static-return-error
never
bool(true)
static
bool(false)
