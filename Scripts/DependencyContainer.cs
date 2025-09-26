using UnityEngine;

public static class DependencyContainer
{
    public static IObjectAdapter CreateObjectAdapter()
    {
        if (ObjectManager.Instance == null)
        {
            Debug.LogError("ObjectManager instance is not available!");
            return null;
        }

        var entityManager = ObjectManager.Instance;
        var dataParser = new EntityDataParser();
        return new ObjectAdapter(entityManager, dataParser);
    }

    public static WebSocketCommandHandler CreateCommandHandler()
    {
        var objectAdapter = CreateObjectAdapter();
        if (objectAdapter == null)
        {
            Debug.LogError("Failed to create ObjectAdapter!");
            return null;
        }

        var entityManager = ObjectManager.Instance;
        return new WebSocketCommandHandler(objectAdapter, entityManager);
    }
}