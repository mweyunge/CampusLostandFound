package data;

import model.Item;

import java.util.List;

/** Interface untuk kemampuan mencari barang (ABSTRACTION). */
public interface Searchable {
    List<Item> searchByName(String keyword);
}
