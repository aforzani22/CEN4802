
terraform {
  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 4.6.0"
    }
  }
}

# Connect Terraform to Docker Desktop
provider "docker" {
  host = "npipe:////.//pipe//docker_engine"
}

# Reference the existing Docker image
data "docker_image" "tasktracker" {
  name = "cen4802:monitor"
}

# Create a dedicated network
resource "docker_network" "tasktracker" {
  name   = "cen4802-iac-network"
  driver = "bridge"
}

# Run our application in a Terraform container
resource "docker_container" "tasktracker" {
  name  = "cen4802-iac"
  image = data.docker_image.tasktracker.id

  restart = "unless-stopped"
  memory  = 768

  networks_advanced {
    name = docker_network.tasktracker.name
  }

  ports {
    internal = 8080
    external = 8086
    ip       = "127.0.0.1"
  }
}
