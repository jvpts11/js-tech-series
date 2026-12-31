---
section: sharing_knot
order: 500
---
# KnotHub

KnotHub is the service that keeps the repositories you push with Knot ([](jsc:knot)), and a site to read them, talk about them and hand out what is finished. One for the whole network is enough.

> [!DEFINE] KnotHub
> The service, on a server, that keeps repositories and shows them as a site.

## Starting one

It is installed on a Server, one of the computers in a Server Rack ([](jsc:server_racks)). It does not run on the Mainframe or on a desktop.

1. Put a Server in a Server Rack that is on the network, install a system on it ([](jsc:installing)), and switch it on.
2. Install KnotHub on it. It comes on a USB stick of the Standard era, or from a Mirror that holds it, as knothub ([](jsc:knot_and_knothub)). It takes 64 megabytes (MB) of disk.
3. Leave the Server on. On any computer of the network, open a browser and type the Server's name, such as `http://srv-1`.

It worked when the browser shows KnotHub's page. The repositories are kept on that Server's disk: if you take the Server out of the rack, they go with it.

> [!NOTE]
> The site answers on the Server's web ports while nothing else of the Server holds them. If a site of yours runs on the same Server, put KnotHub on another.

## The site

Your name there is the name of your game, and there is no account to make. Your own page lists your repositories, how much of what you write is in each language, and the days you committed on.

To make a repository, press the + at the top, give it a name and say what it is for. A public one is seen by anyone who reaches the hub. A private one is seen by you and whoever you add. Its page shows the address to push to.

Table: The pages of a repository

| Page | What it is for |
| --- | --- |
| Code | The files of a branch, its commits, and its README.md written out below. Download as .ark puts all of it on your computer. |
| Issues | A list of what is wrong or missing. Anyone may write one, and answer. |
| Merges | A branch, or a fork of somebody else's, that waits to come in. |
| Releases | Versions you call finished. |
| Settings | Who can write, who can see, topics, and deleting it. |

Only the owner writes in a repository, until the owner adds others under Who can write. To change something of somebody else's, press Fork: you get a copy of your own. Push your changes to it, and ask for a merge. The owner reads what changed and brings it in with one press, unless both sides changed the same lines. In that case somebody merges it on a computer, settles them there and pushes.

The bell at the top opens Waiting for you: the open issues and merges of your repositories.

### A release that installs

A release is a commit you give a version to, such as version 1.0. If the commit has a `package.cpk`, the release can put that package on the Mirror as well, and from then on anybody installs your program with the package manager of their system, such as pckmgr install relay on Frames or apt install relay on Debian ([](jsc:sigma_install_community)). The name is the one package.cpk gives, not the repository's.

## From other networks

A network federated with yours reaches the KnotHub by its full name, the Server's and your network's, such as `http://srv-1.old-iron.com`. The port of your gateway decides what it may do: with leave to see, it reads, clones and pulls, and with leave to send, it pushes ([](jsc:fed_rights_table)).

> [!WARNING] Uninstalling KnotHub deletes every repository it keeps, with its issues and releases. Computers that cloned one keep their copy, and can push it to a new hub.

## If something goes wrong

> [!PROBLEM] The browser finds nothing at the Server's name.
> The Server is off, KnotHub is not installed on it, or another program of the Server holds its web ports.

> [!PROBLEM] My push is refused: I may not write there.
> The repository is somebody else's. Ask the owner to add you, or fork it.

> [!PROBLEM] The page says there is nothing at this address.
> It was deleted, or it is private and you are not among those who see it.

> [!PROBLEM] The release is out, but not on the Mirror.
> The page says why: the commit has no package.cpk, a file it names is not there, or no Mirror of the network takes what you publish.

> [!SEE] jsc:knot, jsc:server_racks, jsc:sigma_package_manifest
