--TEST--
PHP 8.1 unit and backed enums.
--FILE--
<?php

enum Suit {
    case Hearts;
    case Clubs;
}

enum Status: string {
    case Draft = 'draft';
    case Published = 'published';
}

function keepSuit(Suit $s): Suit {
    return $s;
}

echo Suit::Hearts->name, "\n";
echo Status::Published->name, ':', Status::Published->value, "\n";
var_dump(Suit::Hearts === Suit::cases()[0]);
var_dump(Status::from('draft') === Status::Draft);
var_dump(Status::tryFrom('missing'));
var_dump(keepSuit(Suit::Clubs) === Suit::Clubs);
var_dump(Suit::Hearts instanceof UnitEnum);
var_dump(Status::Draft instanceof BackedEnum);
var_dump(enum_exists('Suit'));

$serialized = serialize(Status::Draft);
echo $serialized, "\n";
var_dump(unserialize($serialized) === Status::Draft);

$reflection = new ReflectionEnum(Status::class);
var_dump($reflection->isEnum());
var_dump($reflection->isBacked());
echo $reflection->getBackingType()->getName(), "\n";
echo $reflection->getCase('Published')->getBackingValue(), "\n";
echo count($reflection->getCases()), "\n";

?>
--EXPECT--
Hearts
Published:published
bool(true)
bool(true)
NULL
bool(true)
bool(true)
bool(true)
bool(true)
E:12:"Status:Draft";
bool(true)
bool(true)
bool(true)
string
published
2
