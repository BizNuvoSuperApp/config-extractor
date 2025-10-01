# Config Extractor

This is a simple tool configuration extraction tool, to extract information from a yaml file(s) and merge it into a 
properties file.  Its meant to be used to create a new properties file that can be used as a list of values that can 
then be used while some other scripting.

## Usage

config-extractor --prop PROP_NAME=dot.path.to.extract ... --yaml YAML_FILE --properties PROPERTIES_FILE

## Example

foo.properties file
```yml
foo:
  bar:
    baz: scooby
    doz: daphne
    doo: doo
```

foo.yaml file

```properties
BAZ=fred
DOZ=velma
```

execution

```bash
config-extractor --prop BAZ=foo.bar.baz --prop DOO=foo.bar.doo foo.properties foo.yml
```

result

```properties
BAZ=scooby
DOZ=velma
DOO=doo
```
