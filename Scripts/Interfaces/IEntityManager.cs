using System.Collections.Generic;
using UnityEngine;

public interface IEntityManager
{
    Entity CreateEntity(string type, string name, Vector3 position);
    Entity GetEntity(int id);
    bool RemoveEntity(int id);
    Dictionary<int, Entity> GetAllEntities();
    void ClearAllEntities();
}