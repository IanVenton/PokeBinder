package com.pokemonbinder.pokemonbinderspring.Binder;

import java.util.List;

public interface BinderService {
    void renameBinder(String user, String oldName, String newName);
    void renameBinderOwner(String oldName, String newName);
    void createBinder(String user, String binderName);
    void addCardToBinder(String user, String cardSet, String cardName, int quantity, String binderName);
    void updateCardQuantity(String user, String cardSet, String setNumber, String cardName, int quantity, String binderName);
    void deleteBinder(String user, String binderName);
    void removeCardFromBinder(String user, String binderName, String cardSet, String setNumber, String cardName);
    boolean cardExistsInMaster(String cardSet, String setNumber, String cardName);
    List<UserBinder> getAllBinders();
    List<UserBinder> getBinderByName(String user, String binderName);
    List<UserBinder> searchCardsByName(String user, String cardName);
    List<UserBinder> searchBindersByName(String user, String binderName);
    List<String> getBinderNamesForUser(String user);
    List<UserBinder> getBinder(String user);
    void removeCardFromAllBinders(String set, String name);

}